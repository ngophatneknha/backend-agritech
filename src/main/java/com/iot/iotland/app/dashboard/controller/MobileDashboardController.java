package com.iot.iotland.app.dashboard.controller;

import com.iot.iotland.app.dashboard.dto.DashboardOverviewDtoResponse;
import com.iot.iotland.app.dashboard.service.MobileDashboardService;
import com.iot.iotland.common.enums.ApiPath;
import com.iot.iotland.common.handlers.ApiResponse;
import com.iot.iotland.dashboard.dto.DashboardDTO;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

import static com.iot.iotland.common.utils.TokenUtils.extractToken;

@RestController
@RequestMapping(ApiPath.Mobile.BASE)
@RequiredArgsConstructor
@Tag(
        name = "Mobile Dashboard API",
        description = "API dashboard thống kê cho mobile app"
)
public class MobileDashboardController {

    private final MobileDashboardService mobileDashboardService;

    /**
     * Lấy tổng quan dashboard
     * GET /api/v1/app/dashboard/summary
     *
     * @param authHeader Authorization header chứa Bearer token
     * @return Tổng quan dashboard
     */
    @GetMapping(ApiPath.Mobile.DASHBOARD_SUMMARY)
    public ResponseEntity<ApiResponse<DashboardDTO>> getSummary(
            @RequestHeader("Authorization") String authHeader
    ) {
        String token = extractToken(authHeader);
        DashboardDTO result = mobileDashboardService.getSummary(token);
        return ResponseEntity.ok(ApiResponse.success(result, "Lấy tổng quan dashboard thành công"));
    }

    /**
     * Lấy tổng hợp thông tin dashboard (phân bố chất lượng đất, trạng thái sensor, phân bố pin, top domains)
     * GET /api/v1/app/dashboard/overview
     *
     * @param authHeader Authorization header chứa Bearer token
     * @return Tổng hợp thông tin dashboard
     */
    @GetMapping(ApiPath.Mobile.DASHBOARD_OVERVIEW)
    public ResponseEntity<ApiResponse<DashboardOverviewDtoResponse>> getDashboardOverview(
            @RequestHeader("Authorization") String authHeader
    ) {
        String token = extractToken(authHeader);
        DashboardOverviewDtoResponse result = mobileDashboardService.getDashboardOverview(token);
        return ResponseEntity.ok(ApiResponse.success(result, "Lấy tổng hợp thông tin dashboard thành công"));
    }

    /**
     * Lấy chỉ số trung bình theo loại đất
     * GET /api/v1/app/dashboard/soil/avg-metrics
     *
     * @param authHeader Authorization header chứa Bearer token
     * @return Danh sách chỉ số trung bình theo loại đất
     */
    @GetMapping(ApiPath.Mobile.DASHBOARD_SOIL_AVG_METRICS)
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getAvgMetricsBySoilType(
            @RequestHeader("Authorization") String authHeader
    ) {
        String token = extractToken(authHeader);
        List<Map<String, Object>> result = mobileDashboardService.getAvgMetricsBySoilType(token);
        return ResponseEntity.ok(ApiResponse.success(result, "Lấy chỉ số trung bình theo loại đất thành công"));
    }

    /**
     * Lấy phân bố chất lượng đất
     * GET /api/v1/app/dashboard/soil/quality-distribution
     *
     * @param authHeader Authorization header chứa Bearer token
     * @return Phân bố chất lượng đất
     */
    @GetMapping(ApiPath.Mobile.DASHBOARD_SOIL_QUALITY)
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getSoilQualityDistribution(
            @RequestHeader("Authorization") String authHeader
    ) {
        String token = extractToken(authHeader);
        List<Map<String, Object>> result = mobileDashboardService.getSoilQualityDistribution(token);
        return ResponseEntity.ok(ApiResponse.success(result, "Lấy phân bố chất lượng đất thành công"));
    }

    /**
     * Lấy trạng thái sensor
     * GET /api/v1/app/dashboard/sensors/status
     *
     * @param authHeader Authorization header chứa Bearer token
     * @return Trạng thái sensor
     */
    @GetMapping(ApiPath.Mobile.DASHBOARD_SENSOR_STATUS)
    public ResponseEntity<ApiResponse<Map<String, Object>>> getSensorStatus(
            @RequestHeader("Authorization") String authHeader
    ) {
        String token = extractToken(authHeader);
        Map<String, Object> result = mobileDashboardService.getSensorStatus(token);
        return ResponseEntity.ok(ApiResponse.success(result, "Lấy trạng thái sensor thành công"));
    }

    /**
     * Lấy số sensor mới theo tháng
     * GET /api/v1/app/dashboard/sensors/monthly
     *
     * @param authHeader Authorization header chứa Bearer token
     * @return Số sensor mới theo tháng
     */
    @GetMapping(ApiPath.Mobile.DASHBOARD_SENSOR_MONTHLY)
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getSensorMonthly(
            @RequestHeader("Authorization") String authHeader
    ) {
        String token = extractToken(authHeader);
        List<Map<String, Object>> result = mobileDashboardService.getSensorMonthly(token);
        return ResponseEntity.ok(ApiResponse.success(result, "Lấy số sensor mới theo tháng thành công"));
    }

    /**
     * Lấy phân bố pin
     * GET /api/v1/app/dashboard/battery/distribution
     *
     * @param authHeader Authorization header chứa Bearer token
     * @return Phân bố pin
     */
    @GetMapping(ApiPath.Mobile.DASHBOARD_BATTERY_DISTRIBUTION)
    public ResponseEntity<ApiResponse<Map<String, Object>>> getBatteryDistribution(
            @RequestHeader("Authorization") String authHeader
    ) {
        String token = extractToken(authHeader);
        Map<String, Object> result = mobileDashboardService.getBatteryDistribution(token);
        return ResponseEntity.ok(ApiResponse.success(result, "Lấy phân bố pin thành công"));
    }

    /**
     * Lấy phân bố role user
     * GET /api/v1/app/dashboard/users/role
     *
     * @param authHeader Authorization header chứa Bearer token
     * @return Phân bố role user
     */
    @GetMapping(ApiPath.Mobile.DASHBOARD_USER_ROLE)
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getUserByRole(
            @RequestHeader("Authorization") String authHeader
    ) {
        String token = extractToken(authHeader);
        List<Map<String, Object>> result = mobileDashboardService.getUserByRole(token);
        return ResponseEntity.ok(ApiResponse.success(result, "Lấy phân bố role user thành công"));
    }

    /**
     * Lấy top users theo số sensor
     * GET /api/v1/app/dashboard/users/top-by-sensors
     *
     * @param authHeader Authorization header chứa Bearer token
     * @return Top users theo số sensor
     */
    @GetMapping(ApiPath.Mobile.DASHBOARD_USER_TOP)
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getTopUsersBySensors(
            @RequestHeader("Authorization") String authHeader
    ) {
        String token = extractToken(authHeader);
        List<Map<String, Object>> result = mobileDashboardService.getTopUsersBySensors(token);
        return ResponseEntity.ok(ApiResponse.success(result, "Lấy top users theo số sensor thành công"));
    }

    /**
     * Lấy số user mới theo tháng
     * GET /api/v1/app/dashboard/users/monthly
     *
     * @param authHeader Authorization header chứa Bearer token
     * @return Số user mới theo tháng
     */
    @GetMapping(ApiPath.Mobile.DASHBOARD_USER_MONTHLY)
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getUserMonthly(
            @RequestHeader("Authorization") String authHeader
    ) {
        String token = extractToken(authHeader);
        List<Map<String, Object>> result = mobileDashboardService.getUserMonthly(token);
        return ResponseEntity.ok(ApiResponse.success(result, "Lấy số user mới theo tháng thành công"));
    }

    /**
     * Lấy top domains theo diện tích
     * GET /api/v1/app/dashboard/domains/top-by-area
     *
     * @param authHeader Authorization header chứa Bearer token
     * @return Top domains theo diện tích
     */
    @GetMapping(ApiPath.Mobile.DASHBOARD_DOMAIN_TOP)
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getTopDomainsByArea(
            @RequestHeader("Authorization") String authHeader
    ) {
        String token = extractToken(authHeader);
        List<Map<String, Object>> result = mobileDashboardService.getTopDomainsByArea(token);
        return ResponseEntity.ok(ApiResponse.success(result, "Lấy top domains theo diện tích thành công"));
    }

    /**
     * Lấy số domain mới theo tháng
     * GET /api/v1/app/dashboard/domains/monthly
     *
     * @param authHeader Authorization header chứa Bearer token
     * @return Số domain mới theo tháng
     */
    @GetMapping(ApiPath.Mobile.DASHBOARD_DOMAIN_MONTHLY)
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getDomainMonthly(
            @RequestHeader("Authorization") String authHeader
    ) {
        String token = extractToken(authHeader);
        List<Map<String, Object>> result = mobileDashboardService.getDomainMonthly(token);
        return ResponseEntity.ok(ApiResponse.success(result, "Lấy số domain mới theo tháng thành công"));
    }

    /**
     * Lấy diện tích theo loại đất
     * GET /api/v1/app/dashboard/plots/soil-type
     *
     * @param authHeader Authorization header chứa Bearer token
     * @return Diện tích theo loại đất
     */
    @GetMapping(ApiPath.Mobile.DASHBOARD_PLOT_SOIL_TYPE)
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getSoilType(
            @RequestHeader("Authorization") String authHeader
    ) {
        String token = extractToken(authHeader);
        List<Map<String, Object>> result = mobileDashboardService.getSoilType(token);
        return ResponseEntity.ok(ApiResponse.success(result, "Lấy diện tích theo loại đất thành công"));
    }
}

