package com.iot.iotland.landplot.converter;

import java.util.List;
import java.util.stream.Collectors;

import com.iot.iotland.landplot.dto.request.LandPlotRequestDto;
import com.iot.iotland.landplot.dto.response.LandPlotResponseDto;
import com.iot.iotland.landplot.entity.LandPlot;

public class LandPlotConverter {

    /*** RequestDto -> Entity ***/
    public static LandPlot toEntity(LandPlotRequestDto dto) {
        if (dto == null) return null;
        LandPlot entity = new LandPlot();
        entity.setDomainId(dto.getDomainId());
        entity.setUserId(dto.getUserId());
        entity.setName(dto.getName());
        entity.setArea(dto.getArea());
        entity.setSoilType(dto.getSoilType());
        entity.setLongitude(dto.getLongitude());
        entity.setLatitude(dto.getLatitude());
        return entity;
    }

    /*** ResponseDto -> Entity ***/
    public static LandPlot toEntity(LandPlotResponseDto dto) {
        if (dto == null) return null;
        LandPlot entity = new LandPlot();
        entity.setLandPlotId(dto.getLandPlotId());
        entity.setCodeIotLandplot(dto.getCodeIotLandplot());
        entity.setDomainId(dto.getDomainId());
        entity.setCodeIotDomain(dto.getCodeIotDomain());
        entity.setDomainName(dto.getDomainName());
        entity.setUserId(dto.getUserId());
        entity.setCodeIotUser(dto.getCodeIotUser());
        entity.setUserName(dto.getUserName());
        entity.setPhoneNumber(dto.getPhoneNumber());
        entity.setName(dto.getName());
        entity.setArea(dto.getArea());
        entity.setSoilType(dto.getSoilType());
        entity.setLongitude(dto.getLongitude());
        entity.setLatitude(dto.getLatitude());
        entity.setCreatedAt(dto.getCreatedAt());
        entity.setCreatedBy(dto.getCreatedBy());
        entity.setUpdatedAt(dto.getUpdatedAt());
        entity.setUpdatedBy(dto.getUpdatedBy());
        return entity;
    }

    /*** Entity -> ResponseDto ***/
    public static LandPlotResponseDto toDto(LandPlot entity) {
        if (entity == null) return null;
        return LandPlotResponseDto.builder()
                .landPlotId(entity.getLandPlotId())
                .codeIotLandplot(entity.getCodeIotLandplot())
                .domainId(entity.getDomainId())
                .codeIotDomain(entity.getCodeIotDomain())
                .domainName(entity.getDomainName())
                .userId(entity.getUserId())
                .codeIotUser(entity.getCodeIotUser())
                .userName(entity.getUserName())
                .phoneNumber(entity.getPhoneNumber())
                .name(entity.getName())
                .area(entity.getArea())
                .soilType(entity.getSoilType())
                .longitude(entity.getLongitude())
                .latitude(entity.getLatitude())
                .createdAt(entity.getCreatedAt())
                .createdBy(entity.getCreatedBy())
                .updatedAt(entity.getUpdatedAt())
                .updatedBy(entity.getUpdatedBy())
                .build();
    }

    /*** List<Entity> -> List<ResponseDto> ***/
    public static List<LandPlotResponseDto> toDtoList(List<LandPlot> entities) {
        if (entities == null || entities.isEmpty()) return List.of();
        return entities.stream().map(LandPlotConverter::toDto).collect(Collectors.toList());
    }

    /*** List<ResponseDto> -> List<Entity> ***/
    public static List<LandPlot> toEntityList(List<LandPlotResponseDto> dtos) {
        if (dtos == null || dtos.isEmpty()) return List.of();
        return dtos.stream().map(LandPlotConverter::toEntity).collect(Collectors.toList());
    }
}
