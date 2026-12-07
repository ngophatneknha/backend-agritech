package com.iot.iotland.sensor.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.iot.iotland.sensor.dto.response.SensorReferenceDetailDtoResponse;

@Mapper
public interface SensorReferenceDetailMapper {
    

    SensorReferenceDetailDtoResponse findSensorWithReferencesDetails(@Param("sensorId") Integer sensorId,
    @Param("includeLandPlot") boolean includeLandPlot,
    @Param("includeDomain") boolean includeDomain);
}
