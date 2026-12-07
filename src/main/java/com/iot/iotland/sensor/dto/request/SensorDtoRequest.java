package com.iot.iotland.sensor.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor

/**
 * Request thường chỉ chứa dữ liệu client gửi lên để tạo mới hoặc update
 * Không cần các field hệ thống như createdBy, updatedBy, v..v..
 */
public class SensorDtoRequest {
    // @NotBlank(message = "Mã Cảm biến không được để trống")
    // @Size(min = 3, max = 50, message = "Mã Cảm biến phải từ 3-50 ký tự")
    // @Pattern(regexp = "^[A-Z0-9_]+$", message = "Mã Cảm biến chỉ chứa chữ hoa, số và dấu gạch dưới")
    private String sensorCode;
    
    @NotNull(message = "Trạng thái sensor không được để trống")
    private Boolean status;

//    @Min(value = 1, message = "ID lô đất phải lớn hơn 0")
//    @NotNull(message = "ID lô đất không được để trống")
    private Integer landPlotId;

//    @NotBlank(message = "Mã lô đất không được để trống")
//    @Size(min = 3, max = 50, message = "Mã lô đất phải từ 3-50 ký tự")
//    @Pattern(regexp = "^[A-Z0-9_]+$", message = "Mã lô đất chỉ chứa chữ hoa, số và dấu gạch dưới")
    private String codeLandPlot;
    
//    @Min(value = 1, message = "ID người dùng phải lớn hơn 0")
//    @NotNull(message = "ID người dùng không được để trống")
    private Integer userId;

//    @Min(value = 1, message = "ID domain phải lớn hơn 0")
//    @NotNull(message = "ID domain không được để trống")
    private Integer domainId;

//    @NotBlank(message = "Mã Vùng trồng không được để trống")
//    @Size(min = 3, max = 50, message = "Mã Vùng trồng phải từ 3-50 ký tự")
//    @Pattern(regexp = "^[A-Z0-9_]+$", message = "Mã Vùng trồng chỉ chứa chữ hoa, số và dấu gạch dưới")
    private String codeDomain;
//
//    @Pattern(regexp = "^0\\d{9}$", message = "Số điện thoại VN phải bắt đầu bằng 0 và có 10 chữ số")
    private String userPhoneNumber;

    @JsonFormat(pattern = "yyyy-MM-dd")
    @NotNull(message = "Ngày cài đặt không được để trống")
//    @PastOrPresent(message = "Ngày cài đặt không được là tương lai")
    private LocalDate installDate;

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
}
