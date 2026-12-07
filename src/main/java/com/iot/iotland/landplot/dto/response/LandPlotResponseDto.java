package com.iot.iotland.landplot.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LandPlotResponseDto {

    private Integer landPlotId;
    private String codeIotLandplot;

    private String name;
    private BigDecimal area;
    private String soilType;

    private Integer domainId;
    private String codeIotDomain;
    private String domainName;

    private Integer userId;
    private String codeIotUser;
    private String userName;
    private String phoneNumber;

    private Double longitude;
    private Double latitude;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
    private int createdBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;
    private int updatedBy;
}
