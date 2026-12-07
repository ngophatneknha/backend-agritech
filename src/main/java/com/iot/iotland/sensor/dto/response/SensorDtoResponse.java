package com.iot.iotland.sensor.dto.response;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.iot.iotland.sensor_history.dto.response.SensorHistoryDtoResponse;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder

/**
 * Response thường bao gồm id và các thông tin khác để client đọc được
 */
public class SensorDtoResponse {
    private Integer sensorId;
    private String sensorCode;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate installDate;

    private boolean status;
    private Double thresholdSoilEcMax;
    private Double thresholdSoilEcMin;
    private Double thresholdSoilMoistureMax;
    private Double thresholdSoilMoistureMin;
    private Double thresholdSoilTemperatureMax;
    private Double thresholdSoilTemperatureMin;
    private Double thresholdSoilPhMax;
    private Double thresholdSoilPhMin;
    private Double thresholdNitoMax;
    private Double thresholdNitoMin;
    private Double thresholdPhotphoMax;
    private Double thresholdPhotphoMin;
    private Double thresholdKaliMax;
    private Double thresholdKaliMin;
    private Double thresholdBatteryLevelMax;
    private Double thresholdBatteryLevelMin;
    private Double thresholdAirTemperatureMax;
    private Double thresholdAirTemperatureMin;
    private Double thresholdAirHumidityMax;
    private Double thresholdAirHumidityMin;
    private int landPlotId;
    private int userId;
    private int domainId;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;

    private int createdBy;
    private int updatedBy;

    private String codeIotLandplot;
    private String codeIotDomain;
    private String codeIotUser;

    // History mới nhất của sensor (có thể null nếu chưa có history)
    private SensorHistoryDtoResponse latestHistory;
}
