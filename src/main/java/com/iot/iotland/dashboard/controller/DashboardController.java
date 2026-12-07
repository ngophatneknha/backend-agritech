package com.iot.iotland.dashboard.controller;

import java.util.List;
import java.util.Map;

import com.iot.iotland.user.dto.response.UserResponseDto;
import com.iot.iotland.user.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.iot.iotland.dashboard.dto.DashboardDTO;
import com.iot.iotland.dashboard.service.DashboardService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;
    private final UserService userService;

    private String filter(Authentication auth) {
        boolean isAdmin = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        if (isAdmin) {
            return "%%"; // admin thì không filter
        }

        String username = auth.getName();
        UserResponseDto user = userService.findByUserName(username);
        return "" + user.getUserId();  // user filter theo id
    }

    @GetMapping("/summary")
    public DashboardDTO getSummary(Authentication auth) {
        return dashboardService.getSummary(filter(auth));
    }

    @GetMapping("/users/role")
    public List<Map<String, Object>> getUserByRole() {
        return dashboardService.getUserByRole();
    }

    @GetMapping("/users/status")
    public Map<String, Object> getUserStatus() {
        return dashboardService.getUserStatus();
    }

    @GetMapping("/users/monthly")
    public List<Map<String, Object>> getUserMonthly() {
        return dashboardService.getUserMonthly();
    }

    @GetMapping("/domains/by-user")
    public List<Map<String, Object>> getDomainByUser() {
        return dashboardService.getDomainByUser();
    }

    @GetMapping("/domains/monthly")
    public List<Map<String, Object>> getDomainMonthly() {
        return dashboardService.getDomainMonthly();
    }

    @GetMapping("/sensors/status")
    public Map<String, Object> getSensorStatus(Authentication auth) {
        return dashboardService.getSensorStatus(filter(auth));
    }

    @GetMapping("/sensors/monthly")
    public List<Map<String, Object>> getSensorMonthly() {
        return dashboardService.getSensorMonthly();
    }

    @GetMapping("/sensors/by-domain")
    public List<Map<String, Object>> getSensorByDomain() {
        return dashboardService.getSensorByDomain();
    }

    @GetMapping("/plots/soil-type")
    public List<Map<String, Object>> getSoilType() {
        return dashboardService.getSoilType();
    }

    @GetMapping("/battery/distribution")
    public Map<String, Object> getBatteryDistribution(Authentication auth) {
        return dashboardService.getBatteryDistribution(filter(auth));
    }

    @GetMapping("/soil/quality-distribution")
    public List<Map<String, Object>> getSoilQualityDistribution(Authentication auth) {
        return dashboardService.getSoilQualityDistribution(filter(auth));
    }

    @GetMapping("/sensors/recent-readings")
    public List<Map<String, Object>> getRecentReadings() {
        return dashboardService.getRecentReadings();
    }

    @GetMapping("/domains/top-by-area")
    public List<Map<String, Object>> getTopDomainsByArea(Authentication auth) {
        return dashboardService.getTopDomainsByArea(filter(auth));
    }

    @GetMapping("/maintenance/needed")
    public Map<String, Object> getMaintenanceNeeded() {
        return dashboardService.getMaintenanceNeeded();
    }

    @GetMapping("/soil/avg-metrics")
    public List<Map<String, Object>> getAvgMetricsBySoilType() {
        return dashboardService.getAvgMetricsBySoilType();
    }

    @GetMapping("/users/top-by-sensors")
    public List<Map<String, Object>> getTopUsersBySensors() {
        return dashboardService.getTopUsersBySensors();
    }
}