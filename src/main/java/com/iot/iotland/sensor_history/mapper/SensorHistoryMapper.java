package com.iot.iotland.sensor_history.mapper;

import java.time.LocalDateTime;
import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.iot.iotland.sensor_history.dto.response.SensorHistoryDtoResponse;
import com.iot.iotland.sensor_history.entity.SensorHistory;

@Mapper
public interface SensorHistoryMapper {

    /**
     * Lấy sensor history theo ID
     */
    SensorHistory findById(@Param("sensorHistoryId") int sensorHistoryId);

    /**
     * Lấy tất cả sensor history (ít dùng - chỉ để tương thích)
     */
    List<SensorHistory> findAll();

    /**
     * Tạo mới sensor history
     */
    int insert(SensorHistory sensorHistory);

    /**
     * Cập nhật sensor history
     */
    int update(SensorHistory sensorHistory);

    /**
     * Xóa sensor history theo ID
     */
    int delete(@Param("sensorHistoryId") int sensorHistoryId);

    int deleteBySensorId(@Param("sensorId") int sensorId);

    // Pagination method - params order giống Sensor
    List<SensorHistory> findSensorHistoriesPaged(
            @Param("offset") int offset,
            @Param("size") int size,
            @Param("sensorId") Integer sensorId,
            @Param("landPlotId") Integer landPlotId,
            @Param("domainId") Integer domainId,
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to,
            @Param("quality") String quality,
            @Param("sortOrder") String sortOrder
    );

    // Count method - chỉ cần filter params
    long countSensorHistories(
            @Param("sensorId") Integer sensorId,
            @Param("landPlotId") Integer landPlotId,
            @Param("domainId") Integer domainId,
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to,
            @Param("quality") String quality
    );

    /**
     * Kiểm tra sensor history có tồn tại theo ID
     */
    boolean existsById(@Param("sensorHistoryId") int sensorHistoryId);

    /**
     * Lấy danh sách các tham số theo 1 khoảng thời gian
     *
     * @param startDate: Ngày bắt đầu
     * @param endDate:   Ngày kết thúc
     * @return Danh sách SensorHisResponseDto
     */
    List<SensorHistoryDtoResponse> findByDateRange(@Param("startDate") LocalDateTime startDate,
                                                   @Param("endDate") LocalDateTime endDate,
                                                   @Param("sensorId") Integer sensorId);

    /**
     * Lấy history mới nhất của sensor theo sensorId
     *
     * @param sensorId ID của sensor
     * @return SensorHistory mới nhất hoặc null nếu không có
     */
    SensorHistory findLatestBySensorId(@Param("sensorId") int sensorId);

    /**
     * Lấy tất cả sensor history với filter (không phân trang)
     */
    List<SensorHistory> findSensorHistories(
            @Param("sensorId") Integer sensorId,
            @Param("landPlotId") Integer landPlotId,
            @Param("domainId") Integer domainId,
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to,
            @Param("quality") String quality,
            @Param("sortOrder") String sortOrder
    );

    List<SensorHistory> getLatestBatteryBySensors(@Param("sensorIds") List<Integer> sensorIds);
}
