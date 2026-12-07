package com.iot.iotland.sensor_history.dto.request;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SensorHistoryDtoRequest {
    @NotNull(message = "Mã Cảm biến không được null")
    @Positive(message = "Mã Cảm biến phải > 0")
    private int sensorId;

    @NotNull(message = "Mã lô đất không được null")
    @Positive(message = "Mã lô đất phải > 0")
    private int landPlotId;

    @NotNull(message = "Mã Vùng trồng không được null")
    @Positive(message = "Mã Vùng trồng phải > 0")
    private int domainId;

    @NotNull(message = "Thời gian ghi nhận không được null")
    @PastOrPresent(message = "Thời gian ghi nhận phải ở quá khứ hoặc hiện tại")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime recordAt;

    @NotBlank(message = "Chất lượng không được để trống")
    private String quality;

    @DecimalMin(value = "0.0", inclusive = true, message = "Độ dẫn điện của đất phải >= 0")
    private double soilEc; // độ dẫn điện của đất

    @DecimalMin(value = "0.0", message = "Độ ẩm của đất phải >= 0")
    @DecimalMax(value = "100.0", message = "Độ ẩm của đất phải <= 100")
    private double soilMoisture; // độ ẩm của đất

    @DecimalMin(value = "-50.0", message = "Nhiệt độ của đất phải >= -50")
    @DecimalMax(value = "100.0", message = "Nhiệt độ của đất phải <= 100")
    private double soilTemperature; // nhiệt độ của đất

    @DecimalMin(value = "0.0", message = "pH của đất phải >= 0")
    @DecimalMax(value = "14.0", message = "pH của đất phải <= 14")
    private double soilPh; // pH của đất

    @DecimalMin(value = "0.0", message = "Nitơ của đất phải >= 0")
    private double nito; // nitơ của đất

    @DecimalMin(value = "0.0", message = "Photpho của đất phải >= 0")
    private double photpho; // photpho của đất

    @DecimalMin(value = "0.0", message = "Kali của đất phải >= 0")
    private double kali; // kali của đất

    @NotNull(message = "Mức pin không được null")
    @Min(value = 0, message = "Mức pin phải >= 0")
    @Max(value = 100, message = "Mức pin phải <= 100")
    private int batteryLevel;

    @NotNull(message = "Nhiệt độ không khí không được null")
    private double airTemperature;

    @NotNull(message = "Độ ẩm không khí không được null")
    private double airHumidity;
}
