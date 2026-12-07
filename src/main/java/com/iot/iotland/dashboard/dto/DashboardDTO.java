package com.iot.iotland.dashboard.dto;

import lombok.Data;

@Data
public class DashboardDTO {
    private Long totalUsers;
    private Long totalDomains;
    private Long totalPlots;
    private Long totalSensors;
    private Long activeSensors;
    private Long inactiveSensors;

    private Double avgSoilMoisture;
    private Double avgSoilTemperature;
    private Double avgSoilPH;
}

