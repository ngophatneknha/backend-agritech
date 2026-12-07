package com.iot.iotland.sensor_history.service.impl;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import com.iot.iotland.common.utils.AppDateTime;
import com.iot.iotland.sensor.entity.Sensor;
import com.iot.iotland.sensor.mapper.SensorMapper;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.iot.iotland.common.enums.ErrorCode;
import com.iot.iotland.common.exception.AppException;
import com.iot.iotland.common.handlers.PageResponse;
import com.iot.iotland.sensor_history.converter.SensorHistoryConvert;
import com.iot.iotland.sensor_history.dto.request.SensorHistoryDtoRequest;
import com.iot.iotland.sensor_history.dto.response.SensorHistoryDtoResponse;
import com.iot.iotland.sensor_history.entity.SensorHistory;
import com.iot.iotland.sensor_history.mapper.SensorHistoryMapper;
import com.iot.iotland.sensor_history.service.SensorHistoryService;
import com.iot.iotland.user.entity.User;
import com.iot.iotland.user.mapper.UserMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class SensorHistoryServiceImpl implements SensorHistoryService {

    private final SensorHistoryMapper sensorHistoryMapper;
    private final UserMapper userMapper;
    private final SensorMapper sensorMapper;

    @Override
    public SensorHistoryDtoResponse getSensorHistoryById(int sensorHistoryId) {
        SensorHistory entity = sensorHistoryMapper.findById(sensorHistoryId);
        return entity != null ? SensorHistoryConvert.entityToResponse(entity) : null;
    }

    @Transactional
    @Override
    public SensorHistoryDtoResponse createSensorHistory(SensorHistoryDtoRequest request) {
        validateSensorHistoryRequest(request);
        
        SensorHistory entity = SensorHistoryConvert.convertDtoRequestToEntity(request);
        applyThresholdsFromSensor(entity, sensorMapper.findById(request.getSensorId()));
        
        // Set audit fields
        LocalDateTime now = AppDateTime.nowUtc7();
        Integer currentUserId = getCurrentUserId();
        
        entity.setCreatedAt(now);
        entity.setUpdatedAt(now);
        if (currentUserId != null) {
            entity.setCreatedBy(currentUserId);
            entity.setUpdatedBy(currentUserId);
        }
        
        int affected = sensorHistoryMapper.insert(entity);
        if (affected == 0) {
            throw new AppException(ErrorCode.INSERT_SENSOR_HISTORY_FAILED);
        }
        
        return SensorHistoryConvert.entityToResponse(entity);
    }

    @Transactional
    @Override
    public SensorHistoryDtoResponse updateSensorHistory(int sensorHistoryId, SensorHistoryDtoRequest request) {
        if (!sensorHistoryMapper.existsById(sensorHistoryId)) {
            throw new AppException(ErrorCode.NOT_FOUND_SENSOR_HISTORY);
        }
        
        validateSensorHistoryRequest(request);
        
        SensorHistory entity = SensorHistoryConvert.convertDtoRequestToEntity(request);
        entity.setSensorHistoryId(sensorHistoryId);
        
        entity.setUpdatedAt(AppDateTime.nowUtc7());
        Integer currentUserId = getCurrentUserId();
        if (currentUserId != null) {
            entity.setUpdatedBy(currentUserId);
        }
        
        int affected = sensorHistoryMapper.update(entity);
        if (affected == 0) {
            throw new AppException(ErrorCode.UPDATE_SENSOR_HISTORY_FAILED);
        }
        
        SensorHistory updated = sensorHistoryMapper.findById(sensorHistoryId);
        
        return updated != null ? SensorHistoryConvert.entityToResponse(updated) : null;
    }

    @Transactional
    @Override
    public int deleteSensorHistory(int sensorHistoryId) {
        if (!sensorHistoryMapper.existsById(sensorHistoryId)) {
            throw new AppException(ErrorCode.NOT_FOUND_SENSOR_HISTORY);
        }
        return sensorHistoryMapper.delete(sensorHistoryId);
    }

    @Transactional
    @Override
    public PageResponse<SensorHistoryDtoResponse> getSensorHistoriesPaged(
            int page, int size, Integer sensorId, Integer landPlotId, Integer domainId,
            LocalDateTime from, LocalDateTime to, String quality, String sortOrder) {
        
        page = Math.max(page, 1);
        size = Math.max(size, 1);
        int offset = (page - 1) * size;
        
        List<SensorHistory> entities = sensorHistoryMapper.findSensorHistoriesPaged(
            offset,
            size,
            sensorId,
            landPlotId,
            domainId,
            from,
            to,
            quality,
            sortOrder
        );
        
        long totalElements = sensorHistoryMapper.countSensorHistories(
            sensorId,
            landPlotId,
            domainId,
            from,
            to,
            quality
        );
        
        List<SensorHistoryDtoResponse> dtoResponses = SensorHistoryConvert.listEntityToListResponse(entities);
        int totalPages = (int) Math.ceil((double) totalElements / size);
    
        return PageResponse.<SensorHistoryDtoResponse>builder()
                .content(dtoResponses)
                .pageNumber(page)
                .pageSize(size)
                .totalElements(totalElements)
                .totalPages(totalPages)
                .build();
    }

    private void validateSensorHistoryRequest(SensorHistoryDtoRequest request) {
        if (request == null) {
            throw new AppException(ErrorCode.UNEXPECTED_EXCEPTION);
        }
        
        // Validate required fields
        if (request.getSensorId() <= 0) {
            throw new AppException(ErrorCode.INVALID_SENSOR_ID);
        }
        if (request.getLandPlotId() <= 0) {
            throw new AppException(ErrorCode.INVALID_PLOT_ID);
        }
        if (request.getDomainId() <= 0) {
            throw new AppException(ErrorCode.INVALID_DOMAIN_ID);
        }
        if (request.getRecordAt() == null) {
            throw new AppException(ErrorCode.INVALID_RECORD_AT);
        }
        
    }

    private Integer getCurrentUserId() {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth != null && auth.isAuthenticated() &&
                auth.getPrincipal() instanceof UserDetails userDetails) {
                
                User user = userMapper.findByUsername(userDetails.getUsername());
                return user != null ? user.getUserId() : null;
            }
        } catch (Exception e) {
            log.error("Error getting current user ID: {}", e.getMessage());
        }
        return null;
    }

    private void applyThresholdsFromSensor(SensorHistory history, Sensor sensor) {
        if (history == null || sensor == null) {
            return;
        }
        history.setThresholdSoilEcMax(sensor.getThresholdSoilEcMax());
        history.setThresholdSoilEcMin(sensor.getThresholdSoilEcMin());
        history.setThresholdSoilMoistureMax(sensor.getThresholdSoilMoistureMax());
        history.setThresholdSoilMoistureMin(sensor.getThresholdSoilMoistureMin());
        history.setThresholdSoilTemperatureMax(sensor.getThresholdSoilTemperatureMax());
        history.setThresholdSoilTemperatureMin(sensor.getThresholdSoilTemperatureMin());
        history.setThresholdSoilPhMax(sensor.getThresholdSoilPhMax());
        history.setThresholdSoilPhMin(sensor.getThresholdSoilPhMin());
        history.setThresholdNitoMax(sensor.getThresholdNitoMax());
        history.setThresholdNitoMin(sensor.getThresholdNitoMin());
        history.setThresholdPhotphoMax(sensor.getThresholdPhotphoMax());
        history.setThresholdPhotphoMin(sensor.getThresholdPhotphoMin());
        history.setThresholdKaliMax(sensor.getThresholdKaliMax());
        history.setThresholdKaliMin(sensor.getThresholdKaliMin());
        history.setThresholdBatteryLevelMax(sensor.getThresholdBatteryLevelMax());
        history.setThresholdBatteryLevelMin(sensor.getThresholdBatteryLevelMin());
        history.setThresholdAirTemperatureMax(sensor.getThresholdAirTemperatureMax());
        history.setThresholdAirTemperatureMin(sensor.getThresholdAirTemperatureMin());
        history.setThresholdAirHumidityMax(sensor.getThresholdAirHumidityMax());
        history.setThresholdAirHumidityMin(sensor.getThresholdAirHumidityMin());
    }

    @Override
    public boolean existsById(int sensorHistoryId) {
        return sensorHistoryMapper.existsById(sensorHistoryId);
    }

    @Override
    public List<SensorHistoryDtoResponse> getSensorHistories(
            Integer sensorId, Integer landPlotId, Integer domainId,
            LocalDateTime from, LocalDateTime to, String quality, String sortOrder) {
        
        List<SensorHistory> entities = sensorHistoryMapper.findSensorHistories(
            sensorId,
            landPlotId,
            domainId,
            from,
            to,
            quality,
            sortOrder
        );
        
        return SensorHistoryConvert.listEntityToListResponse(entities);
    }

    @Override
    public List<SensorHistoryDtoResponse> getLatestBatteryByUser(String iotCodeUser) {

        if (iotCodeUser == null || iotCodeUser.isBlank()) {
            throw new AppException(ErrorCode.UNEXPECTED_EXCEPTION);
        }

        try {
            String[] parts = iotCodeUser.split("\\$");
            int userId = Integer.parseInt(parts[2]); // US$1765944167776$14 -> 14
            // lấy danh sách sensor của user
            List<Integer> sensorIds = sensorMapper.findByUserId(userId)
                    .stream()
                    .map(Sensor::getSensorId)
                    .collect(Collectors.toList());;
            // lấy history mới nhất (chứa battery)
            if (sensorIds.isEmpty()) {
                throw new AppException(ErrorCode.NOT_FOUND_SENSOR_HISTORY);
            }
            List<SensorHistory> entities = sensorHistoryMapper.getLatestBatteryBySensors(sensorIds);

            return SensorHistoryConvert.listEntityToListResponse(entities);

        } catch (Exception e) {
            log.error("Error getting sensor battery for user: {}", iotCodeUser, e);
            throw new AppException(ErrorCode.UNEXPECTED_EXCEPTION);
        }
    }
}
