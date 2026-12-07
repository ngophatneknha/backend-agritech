package com.iot.iotland.mqtt.service;

import com.iot.iotland.mqtt.MqttPublisherService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Slf4j
@Service
public class DeviceStatusSyncService {

    private final MqttPublisherService mqttPublisherService;

    public DeviceStatusSyncService(MqttPublisherService mqttPublisherService) {
        this.mqttPublisherService = mqttPublisherService;
    }

    private final ConcurrentHashMap<String, CompletableFuture<String>> pendingDeviceStatus = new ConcurrentHashMap<>();

    public AwaitResult publishAndAwaitStatus(String requestTopic, String responseTopic, String payload, int timeoutSeconds) {
        String normalizedResponseTopic = normalizeTopic(responseTopic);
        CompletableFuture<String> future = new CompletableFuture<>();

        CompletableFuture<String> existing = pendingDeviceStatus.putIfAbsent(normalizedResponseTopic, future);
        if (existing != null) {
            return AwaitResult.busy(responseTopic);
        }

        try {
            boolean published = mqttPublisherService.publish(requestTopic, payload, 1);
            if (!published) {
                return AwaitResult.error(responseTopic, "PUBLISH_FAILED");
            }

            String responsePayload = future.get(timeoutSeconds, TimeUnit.SECONDS);
            return AwaitResult.success(responseTopic, responsePayload);
        } catch (TimeoutException ex) {
            return AwaitResult.timeout(responseTopic);
        } catch (Exception ex) {
            log.error("Error waiting device-status response on topic: {}", responseTopic, ex);
            return AwaitResult.error(responseTopic, ex.getMessage());
        } finally {
            pendingDeviceStatus.remove(normalizedResponseTopic, future);
        }
    }

    public boolean signalStatusResponse(String topic, String payload) {
        String normalized = normalizeTopic(topic);
        CompletableFuture<String> future = pendingDeviceStatus.remove(normalized);
        if (future == null) {
            return false;
        }

        future.complete(payload);
        return true;
    }

    private String normalizeTopic(String topic) {
        if (topic == null) {
            return "";
        }
        return topic.startsWith("/") ? topic.substring(1) : topic;
    }

    public static class AwaitResult {
        private final boolean success;
        private final boolean busy;
        private final boolean timeout;
        private final String responseTopic;
        private final String responsePayload;
        private final String errorMessage;

        private AwaitResult(boolean success, boolean busy, boolean timeout, String responseTopic, String responsePayload, String errorMessage) {
            this.success = success;
            this.busy = busy;
            this.timeout = timeout;
            this.responseTopic = responseTopic;
            this.responsePayload = responsePayload;
            this.errorMessage = errorMessage;
        }

        public static AwaitResult success(String responseTopic, String responsePayload) {
            return new AwaitResult(true, false, false, responseTopic, responsePayload, null);
        }

        public static AwaitResult busy(String responseTopic) {
            return new AwaitResult(false, true, false, responseTopic, null, "REQUEST_BUSY");
        }

        public static AwaitResult timeout(String responseTopic) {
            return new AwaitResult(false, false, true, responseTopic, null, "DOMAIN_TIMEOUT");
        }

        public static AwaitResult error(String responseTopic, String errorMessage) {
            return new AwaitResult(false, false, false, responseTopic, null, errorMessage);
        }

        public boolean isSuccess() {
            return success;
        }

        public boolean isBusy() {
            return busy;
        }

        public boolean isTimeout() {
            return timeout;
        }

        public String getResponseTopic() {
            return responseTopic;
        }

        public String getResponsePayload() {
            return responsePayload;
        }

        public String getErrorMessage() {
            return errorMessage;
        }
    }
}
