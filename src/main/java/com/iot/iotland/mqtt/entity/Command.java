package com.iot.iotland.mqtt.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Command {
    private Integer mode;      // 0: manual, 1: auto
    private Integer control;   // 0: OFF, 1: ON
    private Schedule schedule;

}
