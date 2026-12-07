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

/**
 * Response bao gồm thông tin Sensor và các bảng liên kết (LandPlot, Domain, User)
 * Dùng cho các API cần thông tin chi tiết đầy đủ
 */
public class SensorWithDetailsDtoResponse {
    private SensorDtoResponse sensor;
    private LandPlotResponseDto landPlot;
    private DomainDtoResponse domain;
    private UserResponseDto user;
}
