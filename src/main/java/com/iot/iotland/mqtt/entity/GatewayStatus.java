package com.iot.iotland.mqtt.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class GatewayStatus {
    private String accountCode;
    private String deviceCode;
    private boolean online;
    private int retryCount;
    private String failureReason;
    private LocalDateTime lastCheckedAt;
    private LocalDateTime lastOnlineAt;
    private LocalDateTime lastOfflineAt;
}