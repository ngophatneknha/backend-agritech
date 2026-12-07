package com.iot.iotland.mqtt.controller;

import com.iot.iotland.mqtt.entity.MqttCommandRequest;
import com.iot.iotland.mqtt.service.MqttCommandService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/mqtt")
@RequiredArgsConstructor
public class MqttApiController {

    private final MqttCommandService mqttCommandService;

    /**
     * Publish command to sensor
     * Topic format: account/{accountId}/device/{deviceId}/sensor/{sensorId}/command
     * Topic example: account/US$1765705990724$13/device/DM$1765705990724$13/sensor/DM$1765705990724$13$002/command
     * <p>
     * Example request body:
     * {
     * "sensor_id": "DM$1765705990724$13$002",
     * "command": {
     * "turnOn": true,
     * "dateTurnOn": "23/11/2005"
     * }
     * }
     */
    @PostMapping("/sensor/command")
    public ResponseEntity<?> publishSensorCommand(
            @RequestParam String accountId,
            @RequestParam String deviceId,
            @RequestParam String sensorId,
            @RequestBody MqttCommandRequest request) {

        return mqttCommandService.hanleCommandRequest(accountId, deviceId, sensorId, request);
    }
}
