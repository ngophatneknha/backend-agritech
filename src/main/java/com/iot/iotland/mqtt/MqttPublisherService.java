package com.iot.iotland.mqtt;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.integration.support.MessageBuilder;
import org.springframework.messaging.MessageChannel;
import org.springframework.stereotype.Service;


/**
 * Đây là service giùm để publish data/command xuống cho Gateway/App/Web-App
 *
 */

@Slf4j
@Service
public class MqttPublisherService {
    private final MessageChannel mqttOutboundChannel;

    public MqttPublisherService(@Qualifier("mqttOutboundChannel") MessageChannel mqttOutboundChannel) {
        this.mqttOutboundChannel = mqttOutboundChannel;
    }

    // Gửi command điều khiển Gateway
    // NOTE: Use for test
    public void publishCommandToGateway(String gatewayCode, String payload) {
        String topic = "iot/gw/" + gatewayCode + "/cmd";
        publish(topic, payload, 1);
    }

    // ============================================
    // Generic publish
    // ============================================
    public boolean publish(String topic, String payload, int qos) {

        log.info("===============================");
        log.info("Publishing command to TOPIC: {}", topic);
        log.info("Publishing with PAYLOAD: {}", payload);
        log.info("Publishing with QOS: {}", qos);

        try {
            mqttOutboundChannel.send(
                    MessageBuilder.withPayload(payload)
                            .setHeader("mqtt_topic", topic)
                            .setHeader("mqtt_qos", qos)
                            .build()
            );
            return true;
        } catch (Exception ex) {
            log.error(ex.getMessage(), ex);
            return false;
        }
    }

}
