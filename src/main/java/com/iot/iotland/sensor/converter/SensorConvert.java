package com.iot.iotland.sensor.converter;

import com.iot.iotland.sensor.dto.request.SensorDtoRequest;
import com.iot.iotland.sensor.dto.response.SensorDtoResponse;
import com.iot.iotland.sensor.dto.response.SensorWithDetailsDtoResponse;
import com.iot.iotland.sensor.entity.Sensor;

import java.util.List;

public class SensorConvert {
    /** Convert từ Entity sang ResponseDTO **/
    public static SensorDtoResponse convertEntityToResponse(Sensor sensor) {
        return SensorDtoResponse.builder()
                .sensorId(sensor.getSensorId())
                .sensorCode(sensor.getSensorCode())
                .status(sensor.isStatus())
                .thresholdSoilEcMax(sensor.getThresholdSoilEcMax())
                .thresholdSoilEcMin(sensor.getThresholdSoilEcMin())
                .thresholdSoilMoistureMax(sensor.getThresholdSoilMoistureMax())
                .thresholdSoilMoistureMin(sensor.getThresholdSoilMoistureMin())
                .thresholdSoilTemperatureMax(sensor.getThresholdSoilTemperatureMax())
                .thresholdSoilTemperatureMin(sensor.getThresholdSoilTemperatureMin())
                .thresholdSoilPhMax(sensor.getThresholdSoilPhMax())
                .thresholdSoilPhMin(sensor.getThresholdSoilPhMin())
                .thresholdNitoMax(sensor.getThresholdNitoMax())
                .thresholdNitoMin(sensor.getThresholdNitoMin())
                .thresholdPhotphoMax(sensor.getThresholdPhotphoMax())
                .thresholdPhotphoMin(sensor.getThresholdPhotphoMin())
                .thresholdKaliMax(sensor.getThresholdKaliMax())
                .thresholdKaliMin(sensor.getThresholdKaliMin())
                .thresholdBatteryLevelMax(sensor.getThresholdBatteryLevelMax())
                .thresholdBatteryLevelMin(sensor.getThresholdBatteryLevelMin())
                .thresholdAirTemperatureMax(sensor.getThresholdAirTemperatureMax())
                .thresholdAirTemperatureMin(sensor.getThresholdAirTemperatureMin())
                .thresholdAirHumidityMax(sensor.getThresholdAirHumidityMax())
                .thresholdAirHumidityMin(sensor.getThresholdAirHumidityMin())
                .landPlotId(sensor.getLandPlotId())
                .domainId(sensor.getDomainId())      
                .userId(sensor.getUserId()) 
                .installDate(sensor.getInstallDate())
                .createdAt(sensor.getCreatedAt())
                .createdBy(sensor.getCreatedBy())
                .updatedAt(sensor.getUpdatedAt())
                .updatedBy(sensor.getUpdatedBy())
                .build();
    }

    /** Convert từ Entity sang ResponseDTO **/
    public static SensorWithDetailsDtoResponse convertEntityToResponseDetail(Sensor sensor) {
        return SensorWithDetailsDtoResponse.builder()
                .sensor(convertEntityToResponse(sensor))
                .build();
    }

    /** Convert từ List Entity sang List ResponseDTO **/
    public static List<SensorDtoResponse> convertListEntityToListResponse(List<Sensor> sensors) {
        return sensors.stream()
                .map(SensorConvert::convertEntityToResponse)
                .toList();
    }

    /** Convert từ RequestDTO sang Entity **/
    public static Sensor convertRequestToEntity(SensorDtoRequest dto) {
        return Sensor.builder()
                .sensorCode(dto.getSensorCode())
                .status(dto.getStatus())
                .thresholdSoilEcMax(dto.getThresholdSoilEcMax())
                .thresholdSoilEcMin(dto.getThresholdSoilEcMin())
                .thresholdSoilMoistureMax(dto.getThresholdSoilMoistureMax())
                .thresholdSoilMoistureMin(dto.getThresholdSoilMoistureMin())
                .thresholdSoilTemperatureMax(dto.getThresholdSoilTemperatureMax())
                .thresholdSoilTemperatureMin(dto.getThresholdSoilTemperatureMin())
                .thresholdSoilPhMax(dto.getThresholdSoilPhMax())
                .thresholdSoilPhMin(dto.getThresholdSoilPhMin())
                .thresholdNitoMax(dto.getThresholdNitoMax())
                .thresholdNitoMin(dto.getThresholdNitoMin())
                .thresholdPhotphoMax(dto.getThresholdPhotphoMax())
                .thresholdPhotphoMin(dto.getThresholdPhotphoMin())
                .thresholdKaliMax(dto.getThresholdKaliMax())
                .thresholdKaliMin(dto.getThresholdKaliMin())
                .thresholdBatteryLevelMax(dto.getThresholdBatteryLevelMax())
                .thresholdBatteryLevelMin(dto.getThresholdBatteryLevelMin())
                .thresholdAirTemperatureMax(dto.getThresholdAirTemperatureMax())
                .thresholdAirTemperatureMin(dto.getThresholdAirTemperatureMin())
                .thresholdAirHumidityMax(dto.getThresholdAirHumidityMax())
                .thresholdAirHumidityMin(dto.getThresholdAirHumidityMin())
                .landPlotId(dto.getLandPlotId())
                .domainId(dto.getDomainId())        
                .userId(dto.getUserId()) 
                .installDate(dto.getInstallDate())
                .build();
    }

    /** Convert từ List RequestDTO sang List Entity **/
    public static List<Sensor> convertListRequestToListEntity(List<SensorDtoRequest> dtoList) {
        return dtoList.stream()
                .map(SensorConvert::convertRequestToEntity)
                .toList();
    }
}
