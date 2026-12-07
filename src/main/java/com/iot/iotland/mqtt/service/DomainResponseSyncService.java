package com.iot.iotland.mqtt.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.iot.iotland.common.utils.AppDateTime;
import com.iot.iotland.mqtt.MqttPublisherService;
import com.iot.iotland.mqtt.constant.MqttCommandStatus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicReference;

@Slf4j
@Service
public class DomainResponseSyncService {

    public enum DomainRequestType { STATUS, COMMAND }

    private final MqttPublisherService mqttPublisherService;
    private final ObjectMapper objectMapper;

    @Value("${mqtt.domain-response-timeout-seconds:8}")
    private int domainResponseTimeoutSeconds;

    private final ConcurrentHashMap<String, PendingDomainRequest> pendingDomainResponses = new ConcurrentHashMap<>();

    public DomainResponseSyncService(MqttPublisherService mqttPublisherService, ObjectMapper objectMapper) {
        this.mqttPublisherService = mqttPublisherService;
        this.objectMapper = objectMapper;
    }

    public DomainResponseAwaitResult publishAndAwaitDomainResponse(
            String accountCode, String deviceCode, String sensorCode, String requestTopic,
            String publishTopic, String publishPayload
    ) {
        return publishAndAwaitDomainResponse(
                accountCode, deviceCode, sensorCode, requestTopic, publishTopic, publishPayload,
                DomainRequestType.COMMAND
        );
    }

    public DomainResponseAwaitResult publishAndAwaitDomainResponse(
            String accountCode, String deviceCode, String sensorCode, String requestTopic,
            String publishTopic, String publishPayload, DomainRequestType requestType
    ) {
        String responseTopic = String.format(
                "account/%s/device/%s/sensor/%s/response-status", accountCode, deviceCode, sensorCode
        );
        String normalizedResponseTopic = normalizeTopic(responseTopic);
        PendingDomainRequest pendingRequest = new PendingDomainRequest(
                requestTopic, accountCode, deviceCode, sensorCode, requestType, new CompletableFuture<>()
        );

        AtomicReference<PendingDomainRequest> blockedBy = new AtomicReference<>();
        pendingDomainResponses.compute(normalizedResponseTopic, (key, current) -> {
            if (current == null) {
                return pendingRequest;
            }
            if (requestType == DomainRequestType.COMMAND && current.requestType == DomainRequestType.STATUS) {
                current.future.completeExceptionally(new RequestSupersededException());
                return pendingRequest;
            }
            blockedBy.set(current);
            return current;
        });

        if (blockedBy.get() != null) {
            publishGatewayBusy(requestTopic, accountCode, deviceCode, sensorCode);
            return DomainResponseAwaitResult.busy(responseTopic);
        }

        try {
            log.info("Waiting for {} response on topic: {} (timeout: {}s)", requestType, responseTopic, domainResponseTimeoutSeconds);
            if (!mqttPublisherService.publish(publishTopic, publishPayload, 1)) {
                return DomainResponseAwaitResult.error(responseTopic, "PUBLISH_FAILED");
            }

            String domainPayload = pendingRequest.future.get(domainResponseTimeoutSeconds, TimeUnit.SECONDS);
            return DomainResponseAwaitResult.success(responseTopic, domainPayload);
        } catch (TimeoutException ex) {
            log.warn("TIMEOUT: Domain did not respond within {}s for topic: {}", domainResponseTimeoutSeconds, responseTopic);
            publishDomainTimeout(pendingRequest);
            return DomainResponseAwaitResult.timeout(responseTopic);
        } catch (ExecutionException ex) {
            if (ex.getCause() instanceof RequestSupersededException) {
                log.debug("Passive status request superseded by a command for topic: {}", responseTopic);
                return DomainResponseAwaitResult.superseded(responseTopic);
            }
            return DomainResponseAwaitResult.error(responseTopic, ex.getCause() == null ? ex.getMessage() : ex.getCause().getMessage());
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            return DomainResponseAwaitResult.error(responseTopic, "INTERRUPTED");
        } catch (Exception ex) {
            log.error("Error waiting for Domain response on topic: {}", responseTopic, ex);
            return DomainResponseAwaitResult.error(responseTopic, ex.getMessage());
        } finally {
            pendingDomainResponses.remove(normalizedResponseTopic, pendingRequest);
        }
    }

    public DomainResponseSignalResult signalDomainResponse(String topic, String payload) {
        PendingDomainRequest pendingRequest = pendingDomainResponses.remove(normalizeTopic(topic));
        if (pendingRequest == null) {
            return DomainResponseSignalResult.unmatched();
        }
        pendingRequest.future.complete(payload);
        return DomainResponseSignalResult.matched(pendingRequest.requestTopic);
    }

    private String normalizeTopic(String topic) {
        return topic == null ? "" : (topic.startsWith("/") ? topic.substring(1) : topic);
    }

    private void publishDomainTimeout(PendingDomainRequest pendingRequest) {
        try {
            Map<String, Object> errorPayload = new HashMap<>();
            errorPayload.put("source", "SERVER");
            errorPayload.put("response", MqttCommandStatus.RESPONSE_STATUS.name());
            errorPayload.put("accountCode", pendingRequest.accountCode);
            errorPayload.put("deviceCode", pendingRequest.deviceCode);
            errorPayload.put("sensorCode", pendingRequest.sensorCode);
            errorPayload.put("data", null);
            errorPayload.put("timestamp", AppDateTime.nowUtc7().toString());
            errorPayload.put("error", "DOMAIN_TIMEOUT: Domain did not respond within " + domainResponseTimeoutSeconds + " seconds.");
            errorPayload.put("statusGateway", MqttCommandStatus.DOMAIN_UNDEFINED.name());
            mqttPublisherService.publish(pendingRequest.requestTopic, objectMapper.writeValueAsString(errorPayload), 1);
        } catch (Exception ex) {
            log.error("Error sending timeout error to client", ex);
        }
    }

    private void publishGatewayBusy(String requestTopic, String accountCode, String deviceCode, String sensorCode) {
        try {
            Map<String, Object> busyPayload = new HashMap<>();
            busyPayload.put("source", "SERVER");
            busyPayload.put("response", MqttCommandStatus.RESPONSE_STATUS.name());
            busyPayload.put("accountCode", accountCode);
            busyPayload.put("deviceCode", deviceCode);
            busyPayload.put("sensorCode", sensorCode);
            busyPayload.put("data", null);
            busyPayload.put("timestamp", AppDateTime.nowUtc7().toString());
            busyPayload.put("error", "REQUEST_BUSY: Previous command is still pending for this sensor.");
            busyPayload.put("statusGateway", MqttCommandStatus.DOMAIN_UNDEFINED.name());
            mqttPublisherService.publish(requestTopic, objectMapper.writeValueAsString(busyPayload), 1);
        } catch (Exception ex) {
            log.error("Error publishing busy response", ex);
        }
    }

    private static class PendingDomainRequest {
        private final String requestTopic;
        private final String accountCode;
        private final String deviceCode;
        private final String sensorCode;
        private final DomainRequestType requestType;
        private final CompletableFuture<String> future;

        private PendingDomainRequest(String requestTopic, String accountCode, String deviceCode, String sensorCode,
                                     DomainRequestType requestType, CompletableFuture<String> future) {
            this.requestTopic = requestTopic;
            this.accountCode = accountCode;
            this.deviceCode = deviceCode;
            this.sensorCode = sensorCode;
            this.requestType = requestType;
            this.future = future;
        }
    }

    private static class RequestSupersededException extends RuntimeException { }

    public static class DomainResponseAwaitResult {
        private final boolean success;
        private final boolean busy;
        private final boolean timeout;
        private final boolean superseded;
        private final String responseTopic;
        private final String domainPayload;
        private final String errorMessage;

        private DomainResponseAwaitResult(boolean success, boolean busy, boolean timeout, boolean superseded,
                                          String responseTopic, String domainPayload, String errorMessage) {
            this.success = success;
            this.busy = busy;
            this.timeout = timeout;
            this.superseded = superseded;
            this.responseTopic = responseTopic;
            this.domainPayload = domainPayload;
            this.errorMessage = errorMessage;
        }

        public static DomainResponseAwaitResult success(String responseTopic, String domainPayload) { return new DomainResponseAwaitResult(true, false, false, false, responseTopic, domainPayload, null); }
        public static DomainResponseAwaitResult busy(String responseTopic) { return new DomainResponseAwaitResult(false, true, false, false, responseTopic, null, "REQUEST_BUSY"); }
        public static DomainResponseAwaitResult timeout(String responseTopic) { return new DomainResponseAwaitResult(false, false, true, false, responseTopic, null, "DOMAIN_TIMEOUT"); }
        public static DomainResponseAwaitResult superseded(String responseTopic) { return new DomainResponseAwaitResult(false, false, false, true, responseTopic, null, "REQUEST_SUPERSEDED"); }
        public static DomainResponseAwaitResult error(String responseTopic, String errorMessage) { return new DomainResponseAwaitResult(false, false, false, false, responseTopic, null, errorMessage); }
        public boolean isSuccess() { return success; }
        public boolean isBusy() { return busy; }
        public boolean isTimeout() { return timeout; }
        public boolean isSuperseded() { return superseded; }
        public String getResponseTopic() { return responseTopic; }
        public String getDomainPayload() { return domainPayload; }
        public String getErrorMessage() { return Objects.requireNonNullElse(errorMessage, "UNKNOWN_ERROR"); }
    }

    public static class DomainResponseSignalResult {
        private final boolean matched;
        private final String requestTopic;
        private DomainResponseSignalResult(boolean matched, String requestTopic) { this.matched = matched; this.requestTopic = requestTopic; }
        public static DomainResponseSignalResult matched(String requestTopic) { return new DomainResponseSignalResult(true, requestTopic); }
        public static DomainResponseSignalResult unmatched() { return new DomainResponseSignalResult(false, null); }
        public boolean isMatched() { return matched; }
        public String getRequestTopic() { return requestTopic; }
    }
}