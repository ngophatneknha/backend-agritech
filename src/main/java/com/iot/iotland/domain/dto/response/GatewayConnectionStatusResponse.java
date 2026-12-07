package com.iot.iotland.domain.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class GatewayConnectionStatusResponse {
    private String status;
    private int retryCount;
    private String failureReason;
    private LocalDateTime lastCheckedAt;
    private LocalDateTime lastOnlineAt;
    private LocalDateTime lastOfflineAt;
}