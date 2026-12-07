package com.iot.iotland.mqtt.entity;

import com.iot.iotland.mqtt.constant.MqttCommandAction;
import com.iot.iotland.mqtt.constant.MqttCommandStatus;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MqttCommand {

    private Integer id;

    private String commandId;

    private String userCode;

    private String codeIotDomain;

    private String codeIotPump;

    private String sensorCode;

    private MqttCommandAction action;

    /**
     * JSON string
     */
    private String payload;

    /**
     * CREATED | SENT | ACKED | COMPLETED | FAILED | TIMEOUT
     */
    private MqttCommandStatus status;

    private String mqttTopic;

    private Integer qos;

    /**
     * JSON string
     */
    private String response;

    private String errorMessage;

    private Integer retryCount;

    private Integer maxRetry;

    private LocalDateTime createdDay;

    private LocalDateTime sentAt;

    private LocalDateTime ackAt;

    private LocalDateTime completedAt;

    private LocalDateTime timeoutAt;

    private Integer createdBy;

    private Integer updatedBy;

    private LocalDateTime updatedDay;

    private Integer duration;
}
