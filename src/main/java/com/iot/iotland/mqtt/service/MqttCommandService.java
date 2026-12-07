package com.iot.iotland.mqtt.service;

import com.iot.iotland.mqtt.entity.MqttCommand;
import com.iot.iotland.mqtt.entity.MqttCommandRequest;
import org.springframework.http.ResponseEntity;

public interface MqttCommandService {
    int insertMqttCommand(MqttCommand mqttCommand);

    int updateMqttCommand(MqttCommand mqttCommand);

    ResponseEntity hanleCommandRequest(String accountId, String deviceId, String sensorId, MqttCommandRequest request);
}
