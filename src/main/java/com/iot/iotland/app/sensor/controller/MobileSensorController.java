package com.iot.iotland.app.sensor.controller;

import com.iot.iotland.app.sensor.service.MobileSensorService;
import com.iot.iotland.common.enums.ApiPath;
import com.iot.iotland.common.handlers.ApiResponse;
import com.iot.iotland.common.handlers.PageResponse;
import com.iot.iotland.sensor.dto.request.SensorThresholdDtoRequest;
import com.iot.iotland.sensor.dto.response.SensorDtoResponse;
import com.iot.iotland.sensor_history.dto.response.SensorHistoryDtoResponse;
import com.iot.iotland.sensor_history.service.SensorHistoryService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

import static com.iot.iotland.common.utils.TokenUtils.extractToken;

@RestController
@RequestMapping(ApiPath.Mobile.BASE)
@RequiredArgsConstructor
@Tag(
        name = "Mobile Sensor API",
        description = "API quản lý cảm biến, trạng thái thiết bị của mobile app"
)
public class MobileSensorController {

    private final MobileSensorService mobileSensorService;
    private final SensorHistoryService sensorHistoryService;

    /**
     * Lấy danh sách sensor của user đăng nhập với phân trang
     * GET /api/v1/app/sensors
     *
     * @param authHeader Authorization header chứa Bearer token
     * @param page       Số trang (mặc định: 1)
     * @param size       Số phần tử mỗi trang (mặc định: 20)
     * @return Danh sách sensor với phân trang
     */
    @GetMapping(ApiPath.Mobile.SENSORS)
    public ResponseEntity<ApiResponse<PageResponse<SensorDtoResponse>>> getSensors(
            @RequestHeader("Authorization") String authHeader,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String codeIotDomain  // Thêm parameter domain
    ) {
        String token = extractToken(authHeader);
        PageResponse<SensorDtoResponse> result = mobileSensorService.getSensorsByUser(
                token, page, size, codeIotDomain);  // Truyền codeIotDomain

        return ResponseEntity.ok(ApiResponse.success(result, "Lấy danh sách sensor thành công"));
    }

    /**
     * Lấy thông tin chi tiết sensor theo ID kèm history mới nhất
     * GET /api/v1/app/sensors/{id}
     *
     * @param id Sensor ID
     * @return Thông tin chi tiết sensor kèm history mới nhất (latestHistory)
     */
    @GetMapping(ApiPath.Mobile.SENSOR_BY_ID)
    public ResponseEntity<ApiResponse<SensorDtoResponse>> getSensorById(@PathVariable("id") int id) {

        SensorDtoResponse result = mobileSensorService.getSensorById(id);

        return ResponseEntity.ok(ApiResponse.success(result, "Lấy thông tin sensor thành công"));
    }

    /**
     * Cập nhật trạng thái tưới tiêu của sensor
     * PUT /api/v1/app/sensors/{id}/status
     *
     * @param id     Sensor ID
     * @param status (true = đang tưới, false = tắt)
     * @return Thông tin sensor sau khi cập nhật
     */
    @PutMapping(ApiPath.Mobile.SENSOR_UPDATE_STATUS)
    public ResponseEntity<ApiResponse<SensorDtoResponse>> updateSensorStatus(
            @PathVariable("id") int id,
            @RequestParam("status") boolean status) {

        SensorDtoResponse result = mobileSensorService.updateSensorStatus(id, status);

        String message = status
                ? "Bật tưới tiêu thành công"
                : "Tắt tưới tiêu thành công";

        return ResponseEntity.ok(ApiResponse.success(result, message));
    }

    @PutMapping(ApiPath.Mobile.SENSOR_UPDATE_THRESHOLDS)
    public ResponseEntity<ApiResponse<SensorDtoResponse>> updateSensorThresholds(
            @PathVariable("id") int id,
            @RequestBody SensorThresholdDtoRequest request) {

        SensorDtoResponse result = mobileSensorService.updateSensorThresholds(id, request);

        return ResponseEntity.ok(ApiResponse.success(result, "Cap nhat nguong cam bien thanh cong"));
    }

    /**
     * Lấy lịch sử sensor với phân trang hoặc không phân trang
     * GET /api/v1/app/sensors/history
     *
     * @param usePagination Có sử dụng phân trang không (mặc định: true)
     * @param page          Số trang (mặc định: 1, chỉ dùng khi usePagination=true)
     * @param size          Số phần tử mỗi trang (mặc định: 10, chỉ dùng khi usePagination=true)
     * @param sensorId      ID của sensor (optional)
     * @param landPlotId    ID của land plot (optional)
     * @param domainId      ID của domain (optional)
     * @param from          Ngày bắt đầu (optional)
     * @param to            Ngày kết thúc (optional)
     * @param quality       Chất lượng (optional)
     * @param sortOrder     Thứ tự sắp xếp (mặc định: DESC)
     * @return Danh sách lịch sử sensor (có phân trang hoặc không)
     */
    @GetMapping(ApiPath.Mobile.SENSOR_HISTORY)
    public ResponseEntity<?> getHistorySensors(
            @RequestParam(defaultValue = "true") boolean usePagination,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Integer sensorId,
            @RequestParam(required = false) Integer landPlotId,
            @RequestParam(required = false) Integer domainId,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime from,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime to,
            @RequestParam(required = false) String quality,
            @RequestParam(defaultValue = "DESC") String sortOrder
    ) {
        if (!usePagination) {
            // Lấy tất cả không phân trang
            return ResponseEntity.ok(
                    ApiResponse.success(
                            sensorHistoryService.getSensorHistories(sensorId, landPlotId, domainId, from, to, quality, sortOrder),
                            "Lấy danh sách lịch sử cảm biến thành công"));
        } else {
            // Lấy với phân trang
            return ResponseEntity.ok(
                    ApiResponse.success(
                            sensorHistoryService.getSensorHistoriesPaged(page, size, sensorId, landPlotId, domainId, from, to, quality, sortOrder),
                            "Lấy danh sách lịch sử cảm biến thành công"));
        }
    }
}

