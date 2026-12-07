package com.iot.iotland.pump.converter;

import com.iot.iotland.pump.dto.request.PumpDtoRequest;
import com.iot.iotland.pump.dto.response.PumpDtoResponse;
import com.iot.iotland.pump.entity.Pump;

import java.util.List;

public class PumpConvert {

    //Convert Entity -> DtoResponse
    public static PumpDtoResponse entityToResponse(Pump pump) {
        if (pump == null) return null;
        return PumpDtoResponse.builder()
                .idPump(pump.getIdPump())
                .pumpName(pump.getPumpName())
                .codePump(pump.getCodePump())
                .pumpMode(pump.getPumpMode())
                .startTime(pump.getStartTime())
                .endTime(pump.getEndTime())
                .isActive(pump.getIsActive())
                .idDomain(pump.getIdDomain())
                .createdBy(pump.getCreatedBy())
                .createdAt(pump.getCreatedAt())
                .updatedBy(pump.getUpdatedBy())
                .updatedAt(pump.getUpdatedAt())
                .codeIotPump(pump.getCodeIotPump())
                .build();
    }

    //Convert List<Entity> -> List<DtoResponse>
    public static List<PumpDtoResponse> listEntityToListResponse(List<Pump> listPump) {
        if (listPump == null || listPump.isEmpty()) return null;
        return listPump
                .stream()
                .map(PumpConvert::entityToResponse)
                .toList();
    }

    //Convert DtoRequest -> Entity
    public static Pump convertDtoRequestToEntity(PumpDtoRequest pumpDtoRequest) {
        if (pumpDtoRequest == null) return null;
        Pump pump = new Pump();
        pump.setPumpName(pumpDtoRequest.getPumpName());
        pump.setPumpMode(pumpDtoRequest.getPumpMode());
        pump.setStartTime(pumpDtoRequest.getStartTime());
        pump.setEndTime(pumpDtoRequest.getEndTime());
        pump.setIsActive(pumpDtoRequest.getIsActive());
        pump.setIdDomain(pumpDtoRequest.getIdDomain());
        pump.setCodeIotPump(pumpDtoRequest.getCodeIotPump());
        return pump;
    }

    //Convert List<DtoRequest> -> Entity
    public static List<Pump> listRequestToEntity(List<PumpDtoRequest> listRequest) {
        if (listRequest == null || listRequest.isEmpty()) return null;
        return listRequest.stream().map(PumpConvert::convertDtoRequestToEntity).toList();
    }
}
