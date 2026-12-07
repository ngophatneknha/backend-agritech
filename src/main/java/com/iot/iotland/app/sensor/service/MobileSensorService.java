package com.iot.iotland.app.sensor.service;

import com.iot.iotland.common.handlers.PageResponse;
import com.iot.iotland.sensor.dto.request.SensorThresholdDtoRequest;
import com.iot.iotland.sensor.dto.response.SensorDtoResponse;

public interface MobileSensorService {

    /**
     * Lấy danh sách sensor của user đăng nhập với phân trang
     *
     * @param token JWT access token
     * @param page Số trang (mặc định: 1)
     * @param size Số phần tử mỗi trang (mặc định: 20)
     * @return PageResponse chứa danh sách sensor
     */
    PageResponse<SensorDtoResponse> getSensorsByUser(
            String token,
            int page,
            int size,
            String codeIotDomain  // Thêm parameter
    );

    /**
     * Lấy thông tin chi tiết sensor theo ID kèm history mới nhất
     * 
     * @param sensorId ID của sensor
     * @return SensorDtoResponse chứa thông tin sensor và history mới nhất (latestHistory)
     */
    SensorDtoResponse getSensorById(int sensorId);

    /**
     * Cập nhật trạng thái tưới tiêu của sensor
     * 
     * @param sensorId ID của sensor
     * @param status Trạng thái mới (true = đang tưới, false = tắt)
     * @return SensorDtoResponse sau khi cập nhật
     */
    SensorDtoResponse updateSensorStatus(int sensorId, boolean status);

    SensorDtoResponse updateSensorThresholds(int sensorId, SensorThresholdDtoRequest request);
}

