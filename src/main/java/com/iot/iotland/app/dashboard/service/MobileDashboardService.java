package com.iot.iotland.app.dashboard.service;

import com.iot.iotland.app.dashboard.dto.DashboardOverviewDtoResponse;
import com.iot.iotland.dashboard.dto.DashboardDTO;

import java.util.List;
import java.util.Map;

public interface MobileDashboardService {

    /**
     * Lấy tổng quan dashboard
     *
     * @param token JWT access token
     * @return DashboardDTO chứa tổng quan
     */
    DashboardDTO getSummary(String token);

    /**
     * Lấy tổng hợp thông tin dashboard (phân bố chất lượng đất, trạng thái sensor, phân bố pin, top domains)
     *
     * @param token JWT access token
     * @return DashboardOverviewDtoResponse chứa tất cả thông tin tổng hợp
     */
    DashboardOverviewDtoResponse getDashboardOverview(String token);

    /**
     * Lấy chỉ số trung bình theo loại đất
     *
     * @param token JWT access token
     * @return Danh sách chỉ số trung bình theo loại đất
     */
    List<Map<String, Object>> getAvgMetricsBySoilType(String token);

    /**
     * Lấy phân bố chất lượng đất
     *
     * @param token JWT access token
     * @return Phân bố chất lượng đất
     */
    List<Map<String, Object>> getSoilQualityDistribution(String token);

    /**
     * Lấy trạng thái sensor
     *
     * @param token JWT access token
     * @return Trạng thái sensor
     */
    Map<String, Object> getSensorStatus(String token);

    /**
     * Lấy số sensor mới theo tháng
     *
     * @param token JWT access token
     * @return Số sensor mới theo tháng
     */
    List<Map<String, Object>> getSensorMonthly(String token);

    /**
     * Lấy phân bố pin
     *
     * @param token JWT access token
     * @return Phân bố pin
     */
    Map<String, Object> getBatteryDistribution(String token);

    /**
     * Lấy phân bố role user
     *
     * @param token JWT access token
     * @return Phân bố role user
     */
    List<Map<String, Object>> getUserByRole(String token);

    /**
     * Lấy top users theo số sensor
     *
     * @param token JWT access token
     * @return Top users theo số sensor
     */
    List<Map<String, Object>> getTopUsersBySensors(String token);

    /**
     * Lấy số user mới theo tháng
     *
     * @param token JWT access token
     * @return Số user mới theo tháng
     */
    List<Map<String, Object>> getUserMonthly(String token);

    /**
     * Lấy top domains theo diện tích
     *
     * @param token JWT access token
     * @return Top domains theo diện tích
     */
    List<Map<String, Object>> getTopDomainsByArea(String token);

    /**
     * Lấy số domain mới theo tháng
     *
     * @param token JWT access token
     * @return Số domain mới theo tháng
     */
    List<Map<String, Object>> getDomainMonthly(String token);

    /**
     * Lấy diện tích theo loại đất
     *
     * @param token JWT access token
     * @return Diện tích theo loại đất
     */
    List<Map<String, Object>> getSoilType(String token);
}

