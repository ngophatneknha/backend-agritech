package com.iot.iotland.mqtt.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.iot.iotland.common.utils.AppDateTime;
import com.iot.iotland.mqtt.MqttPublisherService;
import com.iot.iotland.mqtt.entity.GatewayStatus;
import com.iot.iotland.mqtt.mapper.GatewayStatusMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class GatewayStatusService {
    private final GatewayStatusMapper gatewayStatusMapper;
    private final MqttPublisherService mqttPublisherService;
    private final ObjectMapper objectMapper;

    public GatewayStatus find(String accountCode, String deviceCode) {
        return gatewayStatusMapper.findByAccountAndDevice(accountCode, deviceCode);
    }

    public void markOnline(String accountCode, String deviceCode) {
        persistAndPublish(accountCode, deviceCode, true, 0, null);
    }

    public void markOffline(String accountCode, String deviceCode, int retryCount, String reason) {
        persistAndPublish(accountCode, deviceCode, false, retryCount, reason);
    }

    private void persistAndPublish(String accountCode, String deviceCode, boolean online, int retryCount, String reason) {
        LocalDateTime now = AppDateTime.nowUtc7();
        GatewayStatus status = new GatewayStatus();
        status.setAccountCode(accountCode);
        status.setDeviceCode(deviceCode);
        status.setOnline(online);
        status.setRetryCount(retryCount);
        status.setFailureReason(reason);
        status.setLastCheckedAt(now);
        status.setLastOnlineAt(online ? now : null);
        status.setLastOfflineAt(online ? null : now);

        try {
            gatewayStatusMapper.upsert(status);
        } catch (Exception ex) {
            log.error("Cannot persist gateway status for account={} device={}", accountCode, deviceCode, ex);
        }

        try {
            Map<String, Object> data = new HashMap<>();
            data.put("deviceCode", deviceCode);
            data.put("isOnline", online ? 1 : 0);
            data.put("retryCount", retryCount);
            data.put("timestamp", now.toString());
            if (reason != null) {
                data.put("reason", reason);
            }
            Map<String, Object> event = new HashMap<>();
            event.put("source", "SERVER");
            event.put("data", data);
            String topic = String.format("account/%s/device/%s/pub-device-status", accountCode, deviceCode);
            mqttPublisherService.publish(topic, objectMapper.writeValueAsString(event), 1);
        } catch (Exception ex) {
            log.error("Cannot publish gateway status for account={} device={}", accountCode, deviceCode, ex);
        }
    }
}