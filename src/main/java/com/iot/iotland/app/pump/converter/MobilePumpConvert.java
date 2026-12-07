package com.iot.iotland.app.pump.converter;

import com.iot.iotland.app.pump.dto.request.MobilePumpDtoRequest;
import com.iot.iotland.pump.dto.request.PumpDtoRequest;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

public class MobilePumpConvert {

    /**
     * Convert từ MobilePumpDtoRequest (Instant) sang PumpDtoRequest (LocalDateTime)
     *
     * @param mobileRequest MobilePumpDtoRequest với Instant
     * @return PumpDtoRequest với LocalDateTime
     */
    public static PumpDtoRequest convertMobileToStandard(MobilePumpDtoRequest mobileRequest) {
        if (mobileRequest == null) return null;

        PumpDtoRequest standardRequest = PumpDtoRequest.builder()
                .pumpName(mobileRequest.getPumpName())
                .pumpMode(mobileRequest.getPumpMode())
                .isActive(mobileRequest.getIsActive())
                .idDomain(mobileRequest.getIdDomain())
                .codeIotPump(mobileRequest.getCodeIotPump())
                .build();

        // Convert Instant sang LocalDateTime
        if (mobileRequest.getStartTime() != null) {
            LocalDateTime startTime = LocalDateTime.ofInstant(
                    mobileRequest.getStartTime(),
                    ZoneId.systemDefault()
            );
            standardRequest.setStartTime(startTime);
        }

        if (mobileRequest.getEndTime() != null) {
            LocalDateTime endTime = LocalDateTime.ofInstant(
                    mobileRequest.getEndTime(),
                    ZoneId.systemDefault()
            );
            standardRequest.setEndTime(endTime);
        }

        return standardRequest;
    }
}

