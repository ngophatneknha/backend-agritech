package com.iot.iotland.sensor_history.dto.response;

import java.time.LocalDateTime;
import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SensorHistoryDtoResponse {
    private int sensorHistoryId;
    private int sensorId;
    private int landPlotId;
    private int domainId;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime recordAt;

    private String quality;
    private double soilEc;
    private double soilMoisture;
    private double soilTemperature;
    private double soilPh;
    private double nito;
    private double photpho;
    private double kali;
    private int batteryLevel;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
    private int createdBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;
    private int updatedBy;

    private double airTemperature;
    private double airHumidity;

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

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate installDate;
    private boolean status;

    // Dùng cho truy vấn thống kê theo ngày
    private String date;
}
