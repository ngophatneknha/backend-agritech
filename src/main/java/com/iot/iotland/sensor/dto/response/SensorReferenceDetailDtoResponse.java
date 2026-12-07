package com.iot.iotland.sensor.dto.response;

import com.iot.iotland.domain.dto.response.DomainDtoResponse;
import com.iot.iotland.landplot.dto.response.LandPlotResponseDto;
import com.iot.iotland.user.dto.response.UserResponseDto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;



@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SensorReferenceDetailDtoResponse {

    private SensorDtoResponse sensor;
    private LandPlotResponseDto landPlot;  // Panel 1: thông tin landplot
    private DomainDtoResponse domain;      // Panel 2: Thông tin Vùng trồng  
    private UserResponseDto user;          // Thông tin user
    
    
}
