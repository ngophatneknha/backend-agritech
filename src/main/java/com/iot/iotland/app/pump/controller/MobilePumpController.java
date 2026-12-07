package com.iot.iotland.app.pump.controller;

import com.iot.iotland.app.pump.dto.request.MobilePumpDtoRequest;
import com.iot.iotland.app.pump.service.MobilePumpService;
import com.iot.iotland.common.enums.ApiPath;
import com.iot.iotland.common.handlers.ApiResponse;
import com.iot.iotland.common.handlers.PageResponse;
import com.iot.iotland.pump.dto.response.PumpDtoResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static com.iot.iotland.common.utils.TokenUtils.extractToken;

@RestController
@RequestMapping(ApiPath.Mobile.BASE)
@RequiredArgsConstructor
@Tag(
        name = "Mobile Pump API",
        description = "API quản lý máy bơm cho mobile app"
)
public class MobilePumpController {

    private final MobilePumpService mobilePumpService;

    /**
     * Lấy danh sách pump của user đăng nhập với phân trang
     * GET /api/v1/app/pumps
     *
     * @param authHeader Authorization header chứa Bearer token
     * @param page       Số trang (mặc định: 1)
     * @param size       Số phần tử mỗi trang (mặc định: 20)
     * @param codeIotDomain Code IoT của domain (optional)
     * @return Danh sách pump với phân trang
     */
    @GetMapping(ApiPath.Mobile.PUMPS)
    public ResponseEntity<ApiResponse<PageResponse<PumpDtoResponse>>> getPumps(
            @RequestHeader("Authorization") String authHeader,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String codeIotDomain
    ) {
        String token = extractToken(authHeader);
        PageResponse<PumpDtoResponse> result = mobilePumpService.getPumpsByUser(
                token, page, size, codeIotDomain);

        return ResponseEntity.ok(ApiResponse.success(result, "Lấy danh sách máy bơm thành công"));
    }

    /**
     * Lấy thông tin chi tiết pump theo ID
     * GET /api/v1/app/pumps/{id}
     *
     * @param id Pump ID
     * @return Thông tin chi tiết pump
     */
    @GetMapping(ApiPath.Mobile.PUMP_BY_ID)
    public ResponseEntity<ApiResponse<PumpDtoResponse>> getPumpById(@PathVariable("id") int id) {

        PumpDtoResponse result = mobilePumpService.getPumpById(id);

        return ResponseEntity.ok(ApiResponse.success(result, "Lấy thông tin máy bơm thành công"));
    }

    /**
     * Lấy danh sách pump theo domain
     * GET /api/v1/app/pumps/domain/{domainId}
     *
     * @param authHeader Authorization header chứa Bearer token
     * @param domainId   Code IoT của domain
     * @return Danh sách pump theo domain
     */
    @GetMapping(ApiPath.Mobile.PUMP_BY_DOMAIN)
    public ResponseEntity<ApiResponse<List<PumpDtoResponse>>> getPumpsByDomain(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable("domainId") String domainId
    ) {
        String token = extractToken(authHeader);
        List<PumpDtoResponse> result = mobilePumpService.getPumpsByDomain(token, domainId);

        return ResponseEntity.ok(ApiResponse.success(result, "Lấy danh sách máy bơm theo domain thành công"));
    }

    /**
     * Tạo mới hoặc cập nhật pump
     * POST /api/v1/app/pumps
     * - Nếu request có idPump và pump tồn tại -> cập nhật
     * - Nếu không có idPump hoặc pump không tồn tại -> tạo mới
     *
     * @param authHeader Authorization header chứa Bearer token
     * @param request    Thông tin pump cần tạo/cập nhật (sử dụng Instant cho thời gian)
     * @return Thông tin pump sau khi tạo/cập nhật
     */
    @PostMapping(ApiPath.Mobile.PUMPS)
    public ResponseEntity<ApiResponse<PumpDtoResponse>> createOrUpdatePump(
            @RequestHeader("Authorization") String authHeader,
            @RequestBody @Valid MobilePumpDtoRequest request
    ) {
        String token = extractToken(authHeader);
        PumpDtoResponse result = mobilePumpService.createOrUpdatePump(token, request);

        String message = (request.getIdPump() != null && request.getIdPump() > 0)
                ? "Cập nhật máy bơm thành công"
                : "Tạo máy bơm thành công";

        return ResponseEntity.ok(ApiResponse.success(result, message));
    }

    /**
     * Cập nhật trạng thái của pump
     * PUT /api/v1/app/pumps/{id}/status
     *
     * @param id     Pump ID
     * @param isActive Trạng thái mới (true = hoạt động, false = không hoạt động)
     * @return Thông tin pump sau khi cập nhật
     */
    @PutMapping(ApiPath.Mobile.PUMP_UPDATE_STATUS)
    public ResponseEntity<ApiResponse<PumpDtoResponse>> updatePumpStatus(
            @PathVariable("id") int id,
            @RequestParam("isActive") boolean isActive) {

        PumpDtoResponse result = mobilePumpService.updatePumpStatus(id, isActive);

        String message = isActive
                ? "Bật máy bơm thành công"
                : "Tắt máy bơm thành công";

        return ResponseEntity.ok(ApiResponse.success(result, message));
    }
}

