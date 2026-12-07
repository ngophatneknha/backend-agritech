package com.iot.iotland.app.dashboard.service.impl;

import com.iot.iotland.app.dashboard.dto.DashboardOverviewDtoResponse;
import com.iot.iotland.app.dashboard.service.MobileDashboardService;
import com.iot.iotland.auth.security.JwtUtil;
import com.iot.iotland.auth.service.UserAuthService;
import com.iot.iotland.common.enums.ErrorCode;
import com.iot.iotland.common.exception.AppException;
import com.iot.iotland.dashboard.dto.DashboardDTO;
import com.iot.iotland.dashboard.mapper.DashboardMapper;
import com.iot.iotland.dashboard.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class MobileDashboardServiceImpl implements MobileDashboardService {

    private final DashboardService dashboardService;
    private final DashboardMapper dashboardMapper;
    private final JwtUtil jwtUtil;
    private final UserAuthService userAuthService;

    /**
     * Lấy userId từ token và tạo filter string
     */
    private String getFilterFromToken(String token) {
        // Validate token
        if (token == null || token.isEmpty() || !jwtUtil.isValid(token)) {
            throw new AppException(ErrorCode.INVALID_TOKEN);
        }

        // Lấy username từ token
        String username = jwtUtil.getUsernameFromToken(token);
        if (username == null || username.isEmpty()) {
            throw new AppException(ErrorCode.INVALID_TOKEN);
        }

        // Lấy userId từ username
        var user = userAuthService.findUserByUserName(username);
        if (user == null) {
            throw new AppException(ErrorCode.USER_NOT_FOUND);
        }

        // Trả về userId để filter (tương tự như DashboardController.filter())
        return "" + user.getUserId();
    }

    @Override
    public DashboardDTO getSummary(String token) {
        String filter = getFilterFromToken(token);
        return dashboardService.getSummary(filter);
    }

    @Override
    public DashboardOverviewDtoResponse getDashboardOverview(String token) {
        String filter = getFilterFromToken(token);

        // Lấy tất cả 4 thông tin trong một lần
        Map<String, Object> pumpStatistics = dashboardMapper.getPumpStatistics(filter);
        Map<String, Object> sensorStatus = dashboardService.getSensorStatus(filter);
        Map<String, Object> batteryDistribution = dashboardService.getBatteryDistribution(filter);
        List<Map<String, Object>> topDomainsByArea = dashboardService.getTopDomainsByArea(filter);

        return DashboardOverviewDtoResponse.builder()
                .pumpStatistics(pumpStatistics)
                .sensorStatus(sensorStatus)
                .batteryDistribution(batteryDistribution)
                .topDomainsByArea(topDomainsByArea)
                .build();
    }

    @Override
    public List<Map<String, Object>> getAvgMetricsBySoilType(String token) {
        // Validate token nhưng không cần filter vì API này không filter theo user
        getFilterFromToken(token);
        return dashboardService.getAvgMetricsBySoilType();
    }

    @Override
    public List<Map<String, Object>> getSoilQualityDistribution(String token) {
        String filter = getFilterFromToken(token);
        return dashboardService.getSoilQualityDistribution(filter);
    }

    @Override
    public Map<String, Object> getSensorStatus(String token) {
        String filter = getFilterFromToken(token);
        return dashboardService.getSensorStatus(filter);
    }

    @Override
    public List<Map<String, Object>> getSensorMonthly(String token) {
        // Validate token nhưng không cần filter vì API này không filter theo user
        getFilterFromToken(token);
        return dashboardService.getSensorMonthly();
    }

    @Override
    public Map<String, Object> getBatteryDistribution(String token) {
        String filter = getFilterFromToken(token);
        return dashboardService.getBatteryDistribution(filter);
    }

    @Override
    public List<Map<String, Object>> getUserByRole(String token) {
        // Validate token nhưng không cần filter vì API này không filter theo user
        getFilterFromToken(token);
        return dashboardService.getUserByRole();
    }

    @Override
    public List<Map<String, Object>> getTopUsersBySensors(String token) {
        // Validate token nhưng không cần filter vì API này không filter theo user
        getFilterFromToken(token);
        return dashboardService.getTopUsersBySensors();
    }

    @Override
    public List<Map<String, Object>> getUserMonthly(String token) {
        // Validate token nhưng không cần filter vì API này không filter theo user
        getFilterFromToken(token);
        return dashboardService.getUserMonthly();
    }

    @Override
    public List<Map<String, Object>> getTopDomainsByArea(String token) {
        String filter = getFilterFromToken(token);
        return dashboardService.getTopDomainsByArea(filter);
    }

    @Override
    public List<Map<String, Object>> getDomainMonthly(String token) {
        // Validate token nhưng không cần filter vì API này không filter theo user
        getFilterFromToken(token);
        return dashboardService.getDomainMonthly();
    }

    @Override
    public List<Map<String, Object>> getSoilType(String token) {
        // Validate token nhưng không cần filter vì API này không filter theo user
        getFilterFromToken(token);
        return dashboardService.getSoilType();
    }
}

