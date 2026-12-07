package com.iot.iotland.mqtt.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DomainUserDevicePair {
    private String accountCode;
    private String deviceCode;
}
