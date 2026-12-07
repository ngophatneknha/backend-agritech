package com.iot.iotland.app.sensor.service.impl;

import com.iot.iotland.app.sensor.service.MobileSensorService;
import com.iot.iotland.auth.security.JwtUtil;
import com.iot.iotland.auth.service.UserAuthService;
import com.iot.iotland.common.enums.ErrorCode;
import com.iot.iotland.common.exception.AppException;
import com.iot.iotland.common.handlers.PageResponse;
import com.iot.iotland.sensor.dto.request.SensorThresholdDtoRequest;
import com.iot.iotland.sensor.dto.response.SensorDtoResponse;
import com.iot.iotland.sensor.dto.response.SensorWithDetailsDtoResponse;
import com.iot.iotland.sensor.service.SensorService;
import com.iot.iotland.sensor_history.converter.SensorHistoryConvert;
import com.iot.iotland.sensor_history.dto.response.SensorHistoryDtoResponse;
import com.iot.iotland.sensor_history.entity.SensorHistory;
import com.iot.iotland.sensor_history.mapper.SensorHistoryMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MobileSensorServiceImpl implements MobileSensorService {

    private final SensorService sensorService;
    private final SensorHistoryMapper sensorHistoryMapper;
    private final JwtUtil jwtUtil;
    private final UserAuthService userAuthService;  // Thêm để lấy userId

    @Override
    public PageResponse<SensorDtoResponse> getSensorsByUser(
            String token,
            int page,
            int size,
            String codeIotDomain  // Thêm parameter
    ) {
        // Validate token
        if (token == null || token.isEmpty() || !jwtUtil.isValid(token)) {
            throw new AppException(ErrorCode.INVALID_TOKEN);
        }

        // Lấy username từ token
        String username = jwtUtil.getUsernameFromToken(token);
        if (username == null || username.isEmpty()) {
            throw new AppException(ErrorCode.INVALID_TOKEN);
        }

        // Lấy userId từ username (để đảm bảo độc nhất)
        var user = userAuthService.findUserByUserName(username);
        if (user == null) {
            throw new AppException(ErrorCode.USER_NOT_FOUND);
        }
        Integer userId = user.getUserId();

        // Gọi service để lấy danh sách sensor của user (userId từ token) với filter domain
        PageResponse<SensorWithDetailsDtoResponse> result = sensorService.getSensorsWithDetailsPagedByUserId(
                null, // sensorId
                page,
                size,
                null, // sensorCode
                null, // codeIotUser
                codeIotDomain, // codeIotDomain - filter domain
                null, // codeIotLandplot
                null, // status
                null, // sortOrder
                null, // userPhone
                userId // userId - từ token, đảm bảo chỉ lấy sensor của user đăng nhập
        );

        // Extract SensorDtoResponse từ SensorWithDetailsDtoResponse và thêm latestHistory cho mỗi sensor
        List<SensorDtoResponse> sensorDtos = result.getContent().stream()
                .map(SensorWithDetailsDtoResponse::getSensor)
                .map(sensor -> {
                    // Lấy history mới nhất của sensor
                    SensorHistory latestHistoryEntity = sensorHistoryMapper.findLatestBySensorId(sensor.getSensorId());
                    SensorHistoryDtoResponse latestHistory = null;
                    if (latestHistoryEntity != null) {
                        latestHistory = SensorHistoryConvert.entityToResponse(latestHistoryEntity);
                    }
                    // Set latestHistory vào sensor
                    sensor.setLatestHistory(latestHistory);
                    return sensor;
                })
                .collect(Collectors.toList());

        return PageResponse.<SensorDtoResponse>builder()
                .content(sensorDtos)
                .pageNumber(result.getPageNumber())
                .pageSize(result.getPageSize())
                .totalElements(result.getTotalElements())
                .totalPages(result.getTotalPages())
                .build();
    }

    @Override
    public SensorDtoResponse getSensorById(int sensorId) {
        // Gọi service để lấy chi tiết sensor
        SensorWithDetailsDtoResponse sensorWithDetails = sensorService.getSensorWithDetailsById(sensorId);
        
        if (sensorWithDetails == null || sensorWithDetails.getSensor() == null) {
            throw new AppException(ErrorCode.NOT_FOUND_SENSOR);
        }

        SensorDtoResponse sensor = sensorWithDetails.getSensor();

        // Lấy history mới nhất của sensor
        SensorHistory latestHistoryEntity = sensorHistoryMapper.findLatestBySensorId(sensorId);
        SensorHistoryDtoResponse latestHistory = null;
        if (latestHistoryEntity != null) {
            latestHistory = SensorHistoryConvert.entityToResponse(latestHistoryEntity);
        }

        // Set latestHistory vào sensor
        sensor.setLatestHistory(latestHistory);

        return sensor;
    }

    @Override
    public SensorDtoResponse updateSensorStatus(int sensorId, boolean status) {
        // Gọi service để cập nhật status
        SensorWithDetailsDtoResponse sensorWithDetails = sensorService.updateSensorStatus(sensorId, status);
        
        if (sensorWithDetails == null || sensorWithDetails.getSensor() == null) {
            throw new AppException(ErrorCode.NOT_FOUND_SENSOR);
        }

        return sensorWithDetails.getSensor();
    }

    @Override
    public SensorDtoResponse updateSensorThresholds(int sensorId, SensorThresholdDtoRequest request) {
        SensorWithDetailsDtoResponse sensorWithDetails = sensorService.updateSensorThresholds(sensorId, request);

        if (sensorWithDetails == null || sensorWithDetails.getSensor() == null) {
            throw new AppException(ErrorCode.NOT_FOUND_SENSOR);
        }

        return sensorWithDetails.getSensor();
    }
}

