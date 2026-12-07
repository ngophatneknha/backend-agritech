package com.iot.iotland.app.domain.service.impl;

import com.iot.iotland.app.domain.service.MobileDomainService;
import com.iot.iotland.auth.security.JwtUtil;
import com.iot.iotland.auth.dto.response.UserAuthResponseDto;
import com.iot.iotland.auth.service.UserAuthService;
import com.iot.iotland.common.enums.ErrorCode;
import com.iot.iotland.common.exception.AppException;
import com.iot.iotland.domain.dto.response.DomainDtoResponse;
import com.iot.iotland.domain.dto.response.GatewayConnectionStatusResponse;
import com.iot.iotland.domain.service.DomainService;
import com.iot.iotland.mqtt.MqttDeviceStatusScheduler;
import com.iot.iotland.mqtt.entity.GatewayStatus;
import com.iot.iotland.mqtt.service.GatewayStatusService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MobileDomainServiceImpl implements MobileDomainService {
    private final DomainService domainService;
    private final JwtUtil jwtUtil;
    private final UserAuthService userAuthService;
    private final GatewayStatusService gatewayStatusService;
    private final MqttDeviceStatusScheduler mqttDeviceStatusScheduler;

    @Override
    public List<DomainDtoResponse> getDomainsByUser(String token) {
        var user = getAuthenticatedUser(token);
        List<DomainDtoResponse> domains = domainService.findAllByUserId(user.getUserId());
        domains.forEach(domain -> domain.setGatewayStatus(toGatewayStatus(
                gatewayStatusService.find(user.getCodeIotUser(), domain.getCodeIotDomain())
        )));
        return domains;
    }

    @Override
    public void requestConnectionCheck(String token, String codeIotDomain) {
        var user = getAuthenticatedUser(token);
        boolean ownsDomain = domainService.findAllByUserId(user.getUserId()).stream()
                .anyMatch(domain -> codeIotDomain.equals(domain.getCodeIotDomain()));
        if (!ownsDomain) {
            throw new AppException(ErrorCode.NOT_FOUND_DOMAIN);
        }
        mqttDeviceStatusScheduler.requestCheck(user.getCodeIotUser(), codeIotDomain);
    }

    private GatewayConnectionStatusResponse toGatewayStatus(GatewayStatus status) {
        if (status == null) {
            return GatewayConnectionStatusResponse.builder().status("unknown").build();
        }
        return GatewayConnectionStatusResponse.builder()
                .status(status.isOnline() ? "online" : "offline")
                .retryCount(status.getRetryCount())
                .failureReason(status.getFailureReason())
                .lastCheckedAt(status.getLastCheckedAt())
                .lastOnlineAt(status.getLastOnlineAt())
                .lastOfflineAt(status.getLastOfflineAt())
                .build();
    }

    private UserAuthResponseDto getAuthenticatedUser(String token) {
        if (token == null || token.isEmpty() || !jwtUtil.isValid(token)) {
            throw new AppException(ErrorCode.INVALID_TOKEN);
        }
        String username = jwtUtil.getUsernameFromToken(token);
        if (username == null || username.isEmpty()) {
            throw new AppException(ErrorCode.INVALID_TOKEN);
        }
        var user = userAuthService.findUserByUserName(username);
        if (user == null) {
            throw new AppException(ErrorCode.USER_NOT_FOUND);
        }
        return user;
    }
}