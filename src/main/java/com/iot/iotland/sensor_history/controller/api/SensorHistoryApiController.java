package com.iot.iotland.sensor_history.controller.api;

import java.time.LocalDateTime;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.iot.iotland.common.handlers.ApiResponse;
import com.iot.iotland.common.handlers.PageResponse;
import com.iot.iotland.sensor_history.dto.request.SensorHistoryDtoRequest;
import com.iot.iotland.sensor_history.dto.response.SensorHistoryDtoResponse;
import com.iot.iotland.sensor_history.service.SensorHistoryService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/sensor-history")
@RequiredArgsConstructor
public class SensorHistoryApiController {

    private final SensorHistoryService sensorHistoryService;

    @GetMapping
    public ApiResponse<PageResponse<SensorHistoryDtoResponse>> getAll(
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
        return ApiResponse.<PageResponse<SensorHistoryDtoResponse>>builder()
            .success(true)
            .data(sensorHistoryService.getSensorHistoriesPaged(
                page, size, sensorId, landPlotId, domainId, from, to, quality, sortOrder))
            .message("Lấy danh sách lịch sử cảm biến thành công")
            .build();
    }
    

    // ENDPOINT: Lấy sensor history theo ID
    @GetMapping("/{id}")
    public ApiResponse<SensorHistoryDtoResponse> getById(@PathVariable Integer id) {
        return ApiResponse.<SensorHistoryDtoResponse>builder()
            .success(true)
            .message("Lấy thông tin lịch sử cảm biến thành công")
            .data(sensorHistoryService.getSensorHistoryById(id))
            .build();
    }

    // ENDPOINT: Tạo mới sensor history
    @PostMapping
    public ApiResponse<SensorHistoryDtoResponse> create(@RequestBody @Valid SensorHistoryDtoRequest request) {
        return ApiResponse.<SensorHistoryDtoResponse>builder()
            .success(true)
            .message("Tạo lịch sử cảm biến thành công")
            .data(sensorHistoryService.createSensorHistory(request))
            .build();
    }

    // ENDPOINT: Cập nhật sensor history
    @PutMapping("/{id}")
    public ApiResponse<SensorHistoryDtoResponse> update(
            @PathVariable Integer id,
            @RequestBody @Valid SensorHistoryDtoRequest request) {
        return ApiResponse.<SensorHistoryDtoResponse>builder()
            .success(true)
            .message("Cập nhật lịch sử cảm biến thành công")
            .data(sensorHistoryService.updateSensorHistory(id, request))
            .build();
    }

    // ENDPOINT: Xóa sensor history
    @DeleteMapping("/{id}")
    public ApiResponse<Integer> delete(@PathVariable Integer id) {
        return ApiResponse.<Integer>builder()
            .success(true)
            .message("Xóa lịch sử cảm biến thành công")
            .data(sensorHistoryService.deleteSensorHistory(id))
            .build();
    }
}