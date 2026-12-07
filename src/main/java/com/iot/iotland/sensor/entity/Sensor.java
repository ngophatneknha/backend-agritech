package com.iot.iotland.sensor.entity;

import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.iot.iotland.common.entity.BaseEntity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Sensor extends BaseEntity {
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

    // FOREIGN KEYS
    private Integer landPlotId;
    private Integer domainId;
    private Integer userId;
}
