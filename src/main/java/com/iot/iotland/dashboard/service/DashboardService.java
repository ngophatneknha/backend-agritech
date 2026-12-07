package com.iot.iotland.dashboard.service;

import java.util.List;
import java.util.Map;

import com.iot.iotland.dashboard.dto.DashboardDTO;

public interface DashboardService {
    DashboardDTO getSummary(String filter);

    List<Map<String, Object>> getUserByRole();

    Map<String, Object> getUserStatus();

    List<Map<String, Object>> getUserMonthly();

    List<Map<String, Object>> getDomainByUser();

    List<Map<String, Object>> getDomainMonthly();

    Map<String, Object> getSensorStatus(String filter);

    List<Map<String, Object>> getSensorMonthly();

    List<Map<String, Object>> getSensorByDomain();

    List<Map<String, Object>> getSoilType();

    Map<String, Object> getBatteryDistribution(String filter);

    List<Map<String, Object>> getSoilQualityDistribution(String filter);

    List<Map<String, Object>> getRecentReadings();

    List<Map<String, Object>> getTopDomainsByArea(String filter);

    Map<String, Object> getMaintenanceNeeded();

    List<Map<String, Object>> getAvgMetricsBySoilType();
    
    List<Map<String, Object>> getTopUsersBySensors();
}
