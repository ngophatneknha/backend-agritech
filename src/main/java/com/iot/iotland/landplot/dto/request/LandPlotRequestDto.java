package com.iot.iotland.landplot.dto.request;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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
public class LandPlotRequestDto {

    // @NotNull(message = "DomainId không được null")
    private Integer domainId;

    // @NotNull(message = "UserId không được null")
    private Integer userId;

    @NotBlank(message = "Tên lô đất không được để trống")
    private String name;

    @NotNull(message = "Diện tích không được null")
    @DecimalMin(value = "0.0", inclusive = false, message = "Diện tích phải lớn hơn 0")
    private BigDecimal area;

    @NotNull(message = "Loại đất không được null")
    private String soilType;

    @NotNull(message = "Kinh độ không được null")
    @DecimalMin(value = "-180.0", inclusive = false, message = "Kinh độ phải >= -180")
    @DecimalMax(value = "180.0", message = "Kinh độ phải <= 180")
    private Double longitude;

    @NotNull(message = "Vĩ độ không được null")
    @DecimalMin(value = "-90.0", inclusive = false, message = "Vĩ độ phải >= -90")
    @DecimalMax(value = "90.0", message = "Vĩ độ phải <= 90")
    private Double latitude;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
    private int createdBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;
    private int updatedBy;
}
