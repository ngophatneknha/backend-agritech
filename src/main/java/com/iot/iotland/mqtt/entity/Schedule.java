package com.iot.iotland.mqtt.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Schedule {
    private String startTime;
    private String endTime;

    @JsonProperty("duration_minutes")
    private Integer durationMinutes;

    @JsonProperty("repeat_cycle")
    private Integer repeatCycle;
}
