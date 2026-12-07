package com.iot.iotland.sensor.service;

import com.iot.iotland.common.handlers.PageResponse;
import com.iot.iotland.sensor.dto.request.SensorDtoRequest;
import com.iot.iotland.sensor.dto.request.SensorThresholdDtoRequest;
import com.iot.iotland.sensor.dto.response.SensorDtoResponse;
import com.iot.iotland.sensor.dto.response.SensorReferenceDetailDtoResponse;
import com.iot.iotland.sensor.dto.response.SensorWithDetailsDtoResponse;

import java.util.List;


public interface SensorService {

    /**
     * Lấy thông tin một Sensor theo ID.
     *
     * @param sensorId ID của cảm biến cần lấy.
     * @return Đối tượng SensorDtoResponse tương ứng hoặc null nếu không tìm thấy.
     */
    SensorDtoResponse getSensorById(int sensorId);

    /**
     * Thêm mới một Sensor.
     *
     * @param sensorDtoRequest Thông tin cảm biến cần thêm.
     * @return SensorDtoResponse của cảm biến vừa thêm.
     */
    SensorWithDetailsDtoResponse createSensor(SensorDtoRequest sensorDtoRequest);

    /**
     * Cập nhật thông tin một Sensor.
     *
     * @param sensorDtoRequest Thông tin cảm biến cần cập nhật.
     * @return SensorDtoResponse sau khi cập nhật.
     */
    SensorWithDetailsDtoResponse updateSensor(int sensorId, SensorDtoRequest sensorDtoRequest);

    SensorWithDetailsDtoResponse updateSensorThresholds(int sensorId, SensorThresholdDtoRequest request);

    /**
     * Xóa một Sensor theo ID.
     *
     * @param sensorId ID của cảm biến cần xóa.
     * @return Số bản ghi bị xóa.
     */
    int deleteSensor(int sensorId);

    /**
     * Lấy danh sách các Sensor theo phân trang.
     *
     * @param page Số trang (bắt đầu từ 1).
     * @param size Số phần tử trên mỗi trang.
     * @return PageResponse chứa danh sách và thông tin phân trang.
     */
    PageResponse<SensorDtoResponse> getSensorsPaged(
            Integer sensorId,
            int page,
            int size,
            String sensorCode,
            String codeIotUser,
            String codeIotDomain,
            String codeIotLandplot,
            Boolean status,
            String sortOrder,
            String userPhone,
            String userName
    );

    //NEW: VALIDATION METHODS
    void validateSensorReferences(SensorDtoRequest req);

    void validateSensorForUpdate(int sensorId, SensorDtoRequest request);

    /**
     * Kiểm tra sensor có tồn tại không
     */
    boolean existsById(int sensorId);

    /**
     * Kiểm tra sensor code có tồn tại không
     */
    boolean existsBySensorCode(String sensorCode);

    /**
     * Panel 1: Sensor + LandPlot details
     */
    SensorReferenceDetailDtoResponse getSensorWithLandPlot(int sensorId);

    /**
     * Panel 2: Sensor + LandPlot + Domain details
     */
    SensorReferenceDetailDtoResponse getSensorWithAllDetails(int sensorId);

    /**
     * Lấy danh sách Sensor với thông tin chi tiết theo phân trang
     */
    PageResponse<SensorWithDetailsDtoResponse> getSensorsWithDetailsPaged(
            Integer sensorId,
            int page,
            int size,
            String sensorCode,
            String codeIotUser,
            String codeIotDomain,
            String codeIotLandplot,
            Boolean status,
            String sortOrder,
            String userPhone,
            String userName
    );

    /**
     * Lấy thông tin một Sensor với chi tiết theo ID
     */
    SensorWithDetailsDtoResponse getSensorWithDetailsById(int sensorId);

    List<SensorDtoResponse> findByDomainId(int domainId);

    PageResponse<SensorWithDetailsDtoResponse> getSensorsWithDetailsPagedByUsername(
            Integer sensorId,
            int page,
            int size,
            String sensorCode,
            String codeIotUser,
            String codeIotDomain,
            String codeIotLandplot,
            Boolean status,
            String sortOrder,
            String userPhone,
            String userName
    );

    // lấy list sensor của user = codeIotUser
    List<SensorDtoResponse> getSensorStatus(String codeIotUser);

    /**
     * Cập nhật trạng thái tưới tiêu của sensor
     * @param sensorId ID của sensor
     * @param status Trạng thái mới (true = đang tưới, false = tắt)
     * @return SensorWithDetailsDtoResponse sau khi cập nhật
     */
    SensorWithDetailsDtoResponse updateSensorStatus(int sensorId, boolean status);

    // Thêm method mới
    PageResponse<SensorWithDetailsDtoResponse> getSensorsWithDetailsPagedByUserId(
            Integer sensorId, int page, int size,
            String sensorCode, String codeIotUser, String codeIotDomain,
            String codeIotLandplot, Boolean status,
            String sortOrder, String userPhone, Integer userId);
}
