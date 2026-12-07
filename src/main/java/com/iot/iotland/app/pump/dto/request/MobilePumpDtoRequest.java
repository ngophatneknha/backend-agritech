package com.iot.iotland.app.pump.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MobilePumpDtoRequest {

    /**
     * ID của pump (optional) - nếu có thì sẽ update, không có thì sẽ create mới
     */
    private Integer idPump;

    @NotBlank(message = "Tên máy bơm không được để trống")
    private String pumpName;

    private Boolean pumpMode;

    private Instant startTime;

    private Instant endTime;

    private Boolean isActive;

    @NotBlank(message = "ID Domain không được để trống")
    private String idDomain;

    private String codeIotPump;
}

