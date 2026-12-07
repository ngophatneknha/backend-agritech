package com.iot.iotland.dashboard.service.impl;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.iot.iotland.dashboard.dto.DashboardDTO;
import com.iot.iotland.dashboard.mapper.DashboardMapper;
import com.iot.iotland.dashboard.service.DashboardService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final DashboardMapper dashboardMapper;

    @Override
    public DashboardDTO getSummary(String filter) {
        return dashboardMapper.getSummary(filter);
    }

    @Override
    public List<Map<String, Object>> getUserByRole() {
        return dashboardMapper.getUserByRole();
    }

    @Override
    public Map<String, Object> getUserStatus() {
        return dashboardMapper.getUserStatus();
    }

    @Override
    public List<Map<String, Object>> getUserMonthly() {
        return dashboardMapper.getUserMonthly();
    }

    @Override
    public List<Map<String, Object>> getDomainByUser() {
        return dashboardMapper.getDomainByUser();
    }

    @Override
    public List<Map<String, Object>> getDomainMonthly() {
        return dashboardMapper.getDomainMonthly();
    }

    @Override
    public Map<String, Object> getSensorStatus(String filter) {
        return dashboardMapper.getSensorStatus(filter);
    }

    @Override
    public List<Map<String, Object>> getSensorMonthly() {
        return dashboardMapper.getSensorMonthly();
    }

    @Override
    public List<Map<String, Object>> getSensorByDomain() {
        return dashboardMapper.getSensorByDomain();
    }

    @Override
    public List<Map<String, Object>> getSoilType() {
        return dashboardMapper.getSoilType();
    }

    @Override
    public Map<String, Object> getBatteryDistribution(String filter) {
        return dashboardMapper.getBatteryDistribution(filter);
    }

    @Override
    public List<Map<String, Object>> getSoilQualityDistribution(String filter) {
        return dashboardMapper.getSoilQualityDistribution(filter);
    }

    @Override
    public List<Map<String, Object>> getRecentReadings() {
        return dashboardMapper.getRecentReadings();
    }

    @Override
    public List<Map<String, Object>> getTopDomainsByArea(String filter) {
        return dashboardMapper.getTopDomainsByArea(filter);
    }

    @Override
    public Map<String, Object> getMaintenanceNeeded() {
        return dashboardMapper.getMaintenanceNeeded();
    }

    @Override
    public List<Map<String, Object>> getAvgMetricsBySoilType() {
        return dashboardMapper.getAvgMetricsBySoilType();
    }

    @Override
    public List<Map<String, Object>> getTopUsersBySensors() {
        return dashboardMapper.getTopUsersBySensors();
    }
}