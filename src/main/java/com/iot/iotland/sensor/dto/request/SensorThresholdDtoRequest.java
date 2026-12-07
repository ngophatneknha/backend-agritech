package com.iot.iotland.sensor.dto.request;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SensorThresholdDtoRequest {
    @DecimalMin(value = "0.0", message = "Nguong EC phai >= 0")
    private Double thresholdSoilEcMax;
    private Double thresholdSoilEcMin;

    @DecimalMin(value = "0.0", message = "Nguong do am dat phai >= 0")
    @DecimalMax(value = "100.0", message = "Nguong do am dat phai <= 100")
    private Double thresholdSoilMoistureMax;
    private Double thresholdSoilMoistureMin;

    @DecimalMin(value = "0.0", message = "Nguong nhiet do dat phai >= 0")
    private Double thresholdSoilTemperatureMax;
    private Double thresholdSoilTemperatureMin;

    @DecimalMin(value = "0.0", message = "Nguong pH phai >= 0")
    @DecimalMax(value = "14.0", message = "Nguong pH phai <= 14")
    private Double thresholdSoilPhMax;
    private Double thresholdSoilPhMin;

    @DecimalMin(value = "0.0", message = "Nguong Nito phai >= 0")
    private Double thresholdNitoMax;
    private Double thresholdNitoMin;

    @DecimalMin(value = "0.0", message = "Nguong Photpho phai >= 0")
    private Double thresholdPhotphoMax;
    private Double thresholdPhotphoMin;

    @DecimalMin(value = "0.0", message = "Nguong Kali phai >= 0")
    private Double thresholdKaliMax;
    private Double thresholdKaliMin;

    @DecimalMin(value = "0.0", message = "Nguong pin phai >= 0")
    @DecimalMax(value = "100.0", message = "Nguong pin phai <= 100")
    private Double thresholdBatteryLevelMax;
    private Double thresholdBatteryLevelMin;

    @DecimalMin(value = "0.0", message = "Nguong nhiet do khong khi phai >= 0")
    private Double thresholdAirTemperatureMax;
    private Double thresholdAirTemperatureMin;

    @DecimalMin(value = "0.0", message = "Nguong do am khong khi phai >= 0")
    @DecimalMax(value = "100.0", message = "Nguong do am khong khi phai <= 100")
    private Double thresholdAirHumidityMax;
    private Double thresholdAirHumidityMin;
}
