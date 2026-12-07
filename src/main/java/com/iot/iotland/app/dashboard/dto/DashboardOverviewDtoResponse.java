package com.iot.iotland.app.dashboard.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class DashboardOverviewDtoResponse {
    /**
     * Thống kê máy bơm
     */
    private Map<String, Object> pumpStatistics;

    /**
     * Trạng thái sensor
     */
    private Map<String, Object> sensorStatus;

    /**
     * Phân bố pin
     */
    private Map<String, Object> batteryDistribution;

    /**
     * Top domains theo diện tích
     */
    private List<Map<String, Object>> topDomainsByArea;
}

