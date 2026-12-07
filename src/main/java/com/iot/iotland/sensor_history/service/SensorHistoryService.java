package com.iot.iotland.sensor_history.service;

import java.time.LocalDateTime;
import java.util.List;

import com.iot.iotland.common.handlers.PageResponse;
import com.iot.iotland.sensor_history.dto.request.SensorHistoryDtoRequest;
import com.iot.iotland.sensor_history.dto.response.SensorHistoryDtoResponse;

public interface SensorHistoryService {

    /**
     * Lấy thông tin sensor history theo ID
     */
    SensorHistoryDtoResponse getSensorHistoryById(int sensorHistoryId);

    /**
     * Tạo mới sensor history
     */
    SensorHistoryDtoResponse createSensorHistory(SensorHistoryDtoRequest request);

    /**
     * Cập nhật sensor history
     */
    SensorHistoryDtoResponse updateSensorHistory(int sensorHistoryId, SensorHistoryDtoRequest request);

    /**
     * Xóa sensor history
     */
    int deleteSensorHistory(int sensorHistoryId);

    /**
     * Lấy danh sách sensor history với phân trang và filter
     */
    PageResponse<SensorHistoryDtoResponse> getSensorHistoriesPaged(
        int page,
        int size,
        Integer sensorId,
        Integer landPlotId,
        Integer domainId,
        LocalDateTime from,
        LocalDateTime to,
        String quality,
        String sortOrder
    );

    /**
     * Lấy tất cả sensor history với filter (không phân trang)
     */
    List<SensorHistoryDtoResponse> getSensorHistories(
        Integer sensorId,
        Integer landPlotId,
        Integer domainId,
        LocalDateTime from,
        LocalDateTime to,
        String quality,
        String sortOrder
    );

    /**
     * Kiểm tra sensor history có tồn tại không
     */
    boolean existsById(int sensorHistoryId);

    List<SensorHistoryDtoResponse> getLatestBatteryByUser(String iotCodeUser);

}