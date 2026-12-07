package com.iot.iotland.mqtt;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.springframework.integration.annotation.ServiceActivator;
import org.springframework.messaging.Message;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class MqttSubscriberService {
    private final MqttMessageHandler messageHandler;
    private final ObjectMapper objectMapper;

    @ServiceActivator(inputChannel = "mqttInputChannel")
    public void handleMessage(Message<?> message) {
        String topic = (String) message.getHeaders().get("mqtt_receivedTopic");
        String payload = message.getPayload().toString();

        if (topic == null) {
            log.warn("MQTT: Topic is null");
            return;
        }

        // Bỏ qua message do chính server publish để giảm noise và tránh đi vào flow xử lý.
        boolean isStatusTopic = topic.matches("account/.+/device/.+/sensor/.+/request-status");
        if (isStatusTopic) {
            try {
                JsonNode root = objectMapper.readTree(payload);
                if (root.has("source") && "SERVER".equals(root.get("source").asText())) {
                    log.debug("MQTT ignored self-published status message | Topic: {}", topic);
                    return;
                }
            } catch (Exception ignored) {
                // Không phải JSON hợp lệ thì để handler xử lý tiếp.
            }
        }

        log.info("MQTT Received | Topic: {} | Payload: {}", topic, payload);


        /**
         * HANDLE SUBSCRIBER TOPICS WITH PREFIX
         * LOGIC FLOW:
         * B1: Server nhận publish từ MOBILE || SENSOR
         * B2: Check prefix
         * B3: Nếu nó giống hoặc có chứa => Chạy handle và xử lý nghiệp vụ riêng
         * */
        // 1. Sensor data: account/{account_id}/device/{device_id}/sensor/{sensor_id}/data
        if (topic.matches("account/.+/device/.+/sensor/.+/data")) {
            messageHandler.handleSensorData(topic, payload);
        }

        // 2. SENSOR COMMAND: account/{account_id}/device/{device_id}/sensor/{sensor_id}/command
        // NOTE: Maybe don't need because its use API instead
        else if (topic.matches("account/.+/device/.+/sensor/.+/command")) {
            // TODO: TODO: Implement xử lý command nếu server cần consume command topic.
            log.info("MQTT Sensor Command SENSOR COMMAND | Topic: {} | Payload: {}", topic, payload);
        }

        // 3. SENSOR REQUEST STATUS (FROM MOBILE/WEB):
        else if (topic.matches("account/.+/device/.+/sensor/.+/request-status")) {
            log.info("MQTT Received REQUEST STATUS | Topic: {} | Payload: {}", topic, payload);
            messageHandler.handleRequestStatus(topic, payload);

        }

        // 4. SENSOR RESPONSE STATAUS (FROM GATEWAY):
        else if (topic.matches("account/.+/device/.+/sensor/.+/response-status")) {
            log.info("MQTT Received RESPONSE STATUS | Topic: {} | Payload: {}", topic, payload);
            messageHandler.handleResponseStatus(topic, payload);
        }

        // 5. DOMAIN STATUS (FROM GATEWAY):
        else if (topic.matches("account/.+/device/.+/device-status")) {
            log.info("MQTT Received DOMAIN STATUS | Topic: {} | Payload: {}", topic, payload);
            messageHandler.handleConnectStatus(topic, payload);
        }
    }
}