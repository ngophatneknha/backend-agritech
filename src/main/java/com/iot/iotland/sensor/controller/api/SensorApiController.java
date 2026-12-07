package com.iot.iotland.sensor.controller.api;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.iot.iotland.common.enums.ApiPath;
import com.iot.iotland.common.handlers.ApiResponse;
import com.iot.iotland.common.handlers.PageResponse;
import com.iot.iotland.sensor.dto.request.SensorDtoRequest;
import com.iot.iotland.sensor.dto.request.SensorThresholdDtoRequest;
import com.iot.iotland.sensor.dto.response.SensorDtoResponse;
import com.iot.iotland.sensor.dto.response.SensorReferenceDetailDtoResponse;
import com.iot.iotland.sensor.dto.response.SensorWithDetailsDtoResponse;
import com.iot.iotland.sensor.service.SensorService;
import com.iot.iotland.user.dto.response.UserResponseDto;
import com.iot.iotland.user.service.UserService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping(ApiPath.Sensor.ROOT)
@RequiredArgsConstructor
public class SensorApiController {

    private final SensorService sensorService;
    private final UserService userService;

    @GetMapping
    public ApiResponse<PageResponse<SensorDtoResponse>> getAll(
            @RequestParam(required = false) Integer sensorId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String sensorCode,
            @RequestParam(required = false) String codeIotUser,
            @RequestParam(required = false) String codeIotDomain,
            @RequestParam(required = false) String codeIotLandplot,
            @RequestParam(required = false) Boolean status,
            @RequestParam(required = false) String sortOrder,
            @RequestParam(required = false) String userPhone,
            @RequestParam(required = false) String userName
    ) {
        return ApiResponse.<PageResponse<SensorDtoResponse>>builder()
                .success(true)
                .message("Lấy danh sách cảm biến thành công")
                .data(sensorService.getSensorsPaged(
                        sensorId, page, size, sensorCode,
                        codeIotUser, codeIotDomain, codeIotLandplot,
                        status, sortOrder, userPhone, userName))
                .build();
    }

    @GetMapping("/{id}")
    public ApiResponse<SensorDtoResponse> getById(@PathVariable Integer id) {
        return ApiResponse.<SensorDtoResponse>builder()
                .success(true)
                .message("Lấy cảm biến #" + id + " thành công")
                .data(sensorService.getSensorById(id))
                .build();
    }

    @PostMapping
    public ApiResponse<SensorWithDetailsDtoResponse> create(@Valid @RequestBody SensorDtoRequest request) {
        return ApiResponse.<SensorWithDetailsDtoResponse>builder()
                .success(true)
                .message("Tạo cảm biến thành công")
                .data(sensorService.createSensor(request))
                .build();
    }

    @PutMapping("/{id}")
    public ApiResponse<SensorWithDetailsDtoResponse> update(@PathVariable Integer id, @Valid @RequestBody SensorDtoRequest request) {
        return ApiResponse.<SensorWithDetailsDtoResponse>builder()
                .success(true)
                .message("Cập nhật cảm biến thành công")
                .data(sensorService.updateSensor(id, request))
                .build();
    }

    @PutMapping("/{id}/thresholds")
    public ApiResponse<SensorWithDetailsDtoResponse> updateThresholds(
            @PathVariable Integer id,
            @Valid @RequestBody SensorThresholdDtoRequest request) {
        return ApiResponse.<SensorWithDetailsDtoResponse>builder()
                .success(true)
                .message("Cap nhat nguong cam bien thanh cong")
                .data(sensorService.updateSensorThresholds(id, request))
                .build();
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Object> delete(@PathVariable Integer id) {
        sensorService.deleteSensor(id);
        return ApiResponse.builder()
                .success(true)
                .message("Xoá cảm biến thành công")
                .build();
    }

    // ===== GET BY REFERENCE METHODS =====
    @GetMapping("/{id}/domain")
    public ApiResponse<SensorReferenceDetailDtoResponse> getSensorWithLandPlot(@PathVariable Integer id) {
        return ApiResponse.<SensorReferenceDetailDtoResponse>builder()
                .success(true)
                .message("Lấy cảm biến kèm thông tin miền thành công")
                .data(sensorService.getSensorWithLandPlot(id))
                .build();
    }

    @GetMapping("/{id}/domain_and_landplot")
    public ApiResponse<SensorReferenceDetailDtoResponse> getSensorWithAllDetails(@PathVariable Integer id) {
        return ApiResponse.<SensorReferenceDetailDtoResponse>builder()
                .success(true)
                .message("Lấy cảm biến kèm thông tin miền & lô đất thành công")
                .data(sensorService.getSensorWithAllDetails(id))
                .build();
    }

    // ===== SENSOR WITH DETAILS (LIST) =====
    @GetMapping("/with-details")
    public ApiResponse<PageResponse<SensorWithDetailsDtoResponse>> getAllWithDetails(
            @RequestParam(required = false) Integer sensorId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String sensorCode,
            @RequestParam(required = false) String codeIotUser,
            @RequestParam(required = false) String codeIotDomain,
            @RequestParam(required = false) String codeIotLandplot,
            @RequestParam(required = false) Boolean status,
            @RequestParam(required = false) String sortOrder,
            @RequestParam(required = false) String userPhone,
            @RequestParam(required = false) String userName,
            Authentication authentication
    ) {

        String currentUsername = authentication.getName();
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        if (!isAdmin) {
            return ApiResponse.<PageResponse<SensorWithDetailsDtoResponse>>builder()
                    .success(true)
                    .message("Lấy danh sách cảm biến (kèm chi tiết) theo người dùng thành công")
                    .data(sensorService.getSensorsWithDetailsPagedByUsername(
                            sensorId, page, size, sensorCode,
                            codeIotUser, codeIotDomain, codeIotLandplot,
                            status, sortOrder, userPhone, currentUsername))
                    .build();
        }

        return ApiResponse.<PageResponse<SensorWithDetailsDtoResponse>>builder()
                .success(true)
                .message("Lấy danh sách cảm biến (kèm chi tiết) thành công")
                .data(sensorService.getSensorsWithDetailsPaged(
                        sensorId, page, size, sensorCode,
                        codeIotUser, codeIotDomain, codeIotLandplot,
                        status, sortOrder, userPhone, userName))
                .build();
    }

    @GetMapping("/{phone}/users")
    public ApiResponse<UserResponseDto> searchByPhone(@PathVariable Integer phone) {
        return ApiResponse.<UserResponseDto>builder()
                .success(true)
                .message("Lấy người dùng thành công")
                .data(userService.findByPhone(phone))
                .build();
    }


    @GetMapping("/{id}/with-details")
    public ApiResponse<SensorWithDetailsDtoResponse> getByIdWithDetails(@PathVariable Integer id) {
        return ApiResponse.<SensorWithDetailsDtoResponse>builder()
                .success(true)
                .message("Lấy cảm biến #" + id + " (kèm chi tiết) thành công")
                .data(sensorService.getSensorWithDetailsById(id))
                .build();
    }
}
