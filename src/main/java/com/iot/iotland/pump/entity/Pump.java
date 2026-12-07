package com.iot.iotland.pump.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.iot.iotland.common.entity.BaseEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Pump extends BaseEntity {
    private int idPump;
    private String pumpName;
    private String codePump;

    private Boolean pumpMode;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;

    private Boolean isActive;
    private String idDomain;

    private String codeIotPump;
}
