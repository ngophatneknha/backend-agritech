package com.iot.iotland.sensor_history.converter;

import java.util.List;

import com.iot.iotland.sensor_history.dto.request.SensorHistoryDtoRequest;
import com.iot.iotland.sensor_history.dto.response.SensorHistoryDtoResponse;
import com.iot.iotland.sensor_history.entity.SensorHistory;

public class SensorHistoryConvert {

    //Convert Entity -> DtoResponse
    public static SensorHistoryDtoResponse entityToResponse(SensorHistory entity){
        if(entity == null) return null;
        return SensorHistoryDtoResponse.builder()
                .sensorHistoryId(entity.getSensorHistoryId())
                .sensorId(entity.getSensorId())
                .landPlotId(entity.getLandPlotId())
                .domainId(entity.getDomainId())
                .recordAt(entity.getRecordAt())
                .quality(entity.getQuality())
                .soilEc(entity.getSoilEc())
                .soilMoisture(entity.getSoilMoisture())
                .soilTemperature(entity.getSoilTemperature())
                .soilPh(entity.getSoilPh())
                .nito(entity.getNito())
                .photpho(entity.getPhotpho())
                .kali(entity.getKali())
                .batteryLevel(entity.getBatteryLevel())
                .createdAt(entity.getCreatedAt())
                .createdBy(entity.getCreatedBy())
                .updatedAt(entity.getUpdatedAt())
                .updatedBy(entity.getUpdatedBy())
                .airTemperature(entity.getAirTemperature())
                .airHumidity(entity.getAirHumidity())
                .thresholdSoilEcMax(entity.getThresholdSoilEcMax())
                .thresholdSoilEcMin(entity.getThresholdSoilEcMin())
                .thresholdSoilMoistureMax(entity.getThresholdSoilMoistureMax())
                .thresholdSoilMoistureMin(entity.getThresholdSoilMoistureMin())
                .thresholdSoilTemperatureMax(entity.getThresholdSoilTemperatureMax())
                .thresholdSoilTemperatureMin(entity.getThresholdSoilTemperatureMin())
                .thresholdSoilPhMax(entity.getThresholdSoilPhMax())
                .thresholdSoilPhMin(entity.getThresholdSoilPhMin())
                .thresholdNitoMax(entity.getThresholdNitoMax())
                .thresholdNitoMin(entity.getThresholdNitoMin())
                .thresholdPhotphoMax(entity.getThresholdPhotphoMax())
                .thresholdPhotphoMin(entity.getThresholdPhotphoMin())
                .thresholdKaliMax(entity.getThresholdKaliMax())
                .thresholdKaliMin(entity.getThresholdKaliMin())
                .thresholdBatteryLevelMax(entity.getThresholdBatteryLevelMax())
                .thresholdBatteryLevelMin(entity.getThresholdBatteryLevelMin())
                .thresholdAirTemperatureMax(entity.getThresholdAirTemperatureMax())
                .thresholdAirTemperatureMin(entity.getThresholdAirTemperatureMin())
                .thresholdAirHumidityMax(entity.getThresholdAirHumidityMax())
                .thresholdAirHumidityMin(entity.getThresholdAirHumidityMin())
                .installDate(entity.getInstallDate())
                .status(entity.isStatus())
                .date(entity.getDate())
                .build();
    }

    //Convert List<Entity> -> List<DtoResponse>
    public static List<SensorHistoryDtoResponse> listEntityToListResponse(List<SensorHistory> listEntity){
        if(listEntity == null || listEntity.isEmpty()) return null;
        return listEntity
                .stream()
                .map(SensorHistoryConvert::entityToResponse)
                .toList();
    }

    //Convert DtoRequest -> Entity
    public static SensorHistory convertDtoRequestToEntity(SensorHistoryDtoRequest request) {
        if (request == null) return null;
        SensorHistory entity = new SensorHistory();
        entity.setSensorId(request.getSensorId());
        entity.setLandPlotId(request.getLandPlotId());
        entity.setDomainId(request.getDomainId());
        entity.setRecordAt(request.getRecordAt());
        entity.setQuality(request.getQuality());
        entity.setSoilEc(request.getSoilEc());
        entity.setSoilMoisture(request.getSoilMoisture());
        entity.setSoilTemperature(request.getSoilTemperature());
        entity.setSoilPh(request.getSoilPh());
        entity.setNito(request.getNito());
        entity.setPhotpho(request.getPhotpho());
        entity.setKali(request.getKali());
        entity.setBatteryLevel(request.getBatteryLevel());
        entity.setAirHumidity(request.getAirHumidity());
        entity.setAirTemperature(request.getAirTemperature());
        return entity;
    }

    //Convert List<DtoRequest> -> Entity
    public static List<SensorHistory> listRequestToEntity(List<SensorHistoryDtoRequest> listRequest) {
        if (listRequest == null || listRequest.isEmpty()) return null;
        return listRequest.stream().map(SensorHistoryConvert::convertDtoRequestToEntity).toList();
    }
}
