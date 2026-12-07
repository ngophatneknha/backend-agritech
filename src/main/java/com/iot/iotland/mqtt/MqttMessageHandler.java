package com.iot.iotland.mqtt;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.iot.iotland.domain.mapper.DomainMapper;
import com.iot.iotland.common.utils.AppDateTime;
import com.iot.iotland.mqtt.constant.MqttCommandAction;
import com.iot.iotland.mqtt.constant.MqttCommandStatus;
import com.iot.iotland.mqtt.entity.MqttCommand;
import com.iot.iotland.mqtt.service.DeviceStatusSyncService;
import com.iot.iotland.mqtt.service.GatewayStatusService;
import com.iot.iotland.mqtt.service.MqttCommandService;
import com.iot.iotland.mqtt.service.DomainResponseSyncService;
import com.iot.iotland.pump.dto.request.PumpDtoRequest;
import com.iot.iotland.pump.dto.response.PumpDtoResponse;
import com.iot.iotland.pump.service.PumpService;
import com.iot.iotland.sensor.entity.Sensor;
import com.iot.iotland.sensor.mapper.SensorMapper;
import com.iot.iotland.sensor_history.entity.SensorHistory;
import com.iot.iotland.sensor_history.mapper.SensorHistoryMapper;
import com.iot.iotland.user.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import lombok.extern.slf4j.Slf4j;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

@Slf4j
@Service
@RequiredArgsConstructor
public class MqttMessageHandler {

    private final MqttCommandService mqttCommandService;
    private final SensorMapper sensorMapper;
    private final SensorHistoryMapper sensorHistoryMapper;
    private final ObjectMapper objectMapper;
    private final MqttPublisherService mqttPublisherService;
    private final UserMapper userMapper;
    private final DomainMapper domainMapper;
    private final PumpService pumpService;
    private final DomainResponseSyncService domainResponseSyncService;
    private final DeviceStatusSyncService deviceStatusSyncService;
    private final GatewayStatusService gatewayStatusService;

    // ============================================
    // Nhận dữ liệu từ Sensor
    // Topic: /account/{account_id}/device/{device_id}/sensor/{sensor_id}/data
    // ============================================
    public void handleSensorData(String topic, String payload) {
        try {
            // Extract parameters từ topic
            // Format: /account/{account_id}/device/{device_id}/sensor/{sensor_id}/data
            String[] parts = topic.split("/");
            if (parts.length == 7) {
                String accountCode = parts[1];
                String deviceCode = parts[3];
                String sensorCode = parts[5];

                log.info(
                        "Sensor Data | Account={} | Device={} | Sensor={} | Payload={}",
                        accountCode, deviceCode, sensorCode, payload
                );
                gatewayStatusService.markOnline(accountCode, deviceCode);
                /**
                 // Step 1: Lưu vào lịch sử
                 // Step 2: Lưu dữ liệu vào bảng sensor
                 // Step 3: Bắn cờ lên cho Mobile/Web
                 */

                // Step 1:
                MqttCommand mqttCommand = new MqttCommand();
                mqttCommand.setUserCode(accountCode);
                mqttCommand.setCodeIotDomain(deviceCode);
                mqttCommand.setSensorCode(sensorCode);
                mqttCommand.setPayload(payload);
                mqttCommand.setAction(MqttCommandAction.SENSOR_DATA);
                mqttCommand.setStatus(MqttCommandStatus.CREATED);
                mqttCommand.setMqttTopic(topic);
                mqttCommand.setSentAt(AppDateTime.nowUtc7());
                mqttCommand.setCreatedDay(AppDateTime.nowUtc7());
                mqttCommand.setUpdatedDay(AppDateTime.nowUtc7());

                int savedResult = mqttCommandService.insertMqttCommand(mqttCommand);
                if (savedResult > 0) {
                    // STEP 2: Lưu dữ liệu vào sensor_history
                    /**
                     * Tìm sensor theo sensorCode, nếu không tìm thấy thì tạo mới sensor với thông tin cơ bản (sensorCode, deviceCode, accountCode) để đảm bảo có sensorId để lưu vào sensor_history
                     * Sau đó lưu bình thường
                     *
                     * Cập nhật status cho cả bảng sensor
                     * */

                    JsonNode rootNode = objectMapper.readTree(payload);
                    int status = getIntValue(rootNode, "status", 0);

                    Sensor sensor = sensorMapper.findBySensorCode(sensorCode);
                    if (sensor == null) {
                        // Tạo sensor mới
                        Sensor newSensor = Sensor.builder()
                                .sensorCode(sensorCode)
                                .userId(userMapper.findIdByUserCode(accountCode))
                                .domainId(domainMapper.findIdByDomainCode(deviceCode))
                                .status(true) // Mặc định là active khi mới tạo
                                .installDate(LocalDate.now())
                                .landPlotId(0) // Mặc định chưa gắn vào land plot nào ( //NOTE: PLANPLOT KHÔNG CÒN QUẢN LÝ) )
                                .status(status == 1 ? true : false) // Chuyển đổi status từ int sang boolean (1: online/active, 0: offline/inactive)
                                .build();
                        int insertResult = sensorMapper.insert(newSensor);
                        if (insertResult > 0) {
                            log.info("New sensor created with code: {}", sensorCode);
                        } else {
                            log.warn("Failed to create new sensor with code: {}", sensorCode);
                        }
                    }

                    sensor.setStatus(status == 1 ? true : false); // Cập nhật status cho sensor (1: online/active, 0: offline/inactive)
                    sensorMapper.update(sensor);

                    int isSavedSensorHistory = saveSensorHistory(sensorCode, payload);

                    // STEP 3: Bắn cờ lên cho Mobile/Web (account/{accountId}/device/{deviceId}/sensor/{sensorId}/data)
                    if (isSavedSensorHistory > 0) {
                        log.info("Sensor history saved successfully for sensor: {}", sensorCode);
                        String dataTopic = String.format("account/%s/device/%s/sensor/%s/event-data", accountCode, deviceCode, sensorCode);
                        Object eventJson = Map.of(
                                "accountCode", accountCode,
                                "deviceCode", deviceCode,
                                "sensorCode", sensorCode,
                                "flag", 1, // 1: New data from sensor
                                "status", status
                        );
                        String eventPayload = objectMapper.writeValueAsString(eventJson);
                        mqttPublisherService.publish(dataTopic, eventPayload, 1);
                    } else {
                        // Nếu lưu thất bại, bỏ qua không lưu để tránh ảnh hưởng
                        log.error("Failed to save sensor history for sensor: {}", sensorCode);
                    }
                }

            } else {
                log.warn("Invalid sensor data topic format: {}", topic);
            }
        } catch (Exception e) {
            log.error("Error while handling sensor data topic: {}", topic, e);
        }
    }


    // ============================================
    // Handle REQUEST STATUS từ MOBILE/WEB
    // Topic: /account/{account_id}/device/{device_id}/sensor/{sensor_id}/request-status
    // ============================================
    public void handleRequestStatus(String topic, String payload) {

        TopicContext topicContext = parseSensorTopic(topic);
        if (topicContext == null) {
            log.warn("Invalid request-status topic format: {}", topic);
            return;
        }

        String accountCode = topicContext.accountCode;
        String deviceCode = topicContext.deviceCode;
        String sensorCode = topicContext.sensorCode;

        log.info(
                "Sensor Data | Account={} | Device={} | Sensor={} | Payload={}",
                accountCode, deviceCode, sensorCode, payload
        );
                gatewayStatusService.markOnline(accountCode, deviceCode);

        String responseTopic = String.format("account/%s/device/%s/sensor/%s/response-status",
                accountCode, deviceCode, sensorCode);

        /***
         * TODO: SAVE DB REQUEST FROM MOBILE/WEB
         */

        // CHECK: Skip message do chính Server publish để tránh infinite loop
        if (isServerSource(payload)) {
            log.debug("Skipping self-published message on request-status topic");
            return;
        }

        // TODO: FLOW: DOMAIN ->Response<- Server ->Request<- MOBILE/WEB

        final String requestTopic = String.format("account/%s/device/%s/sensor/%s/request-status",
                accountCode, deviceCode, sensorCode);

        try {
            // Publish into Domain to request data from Sensor, sau đó Sensor sẽ trả về response vào topic: account/{accountId}/device/{deviceId}/sensor/{sensorId}/response-status
            // First: Tạo payload để gửi về Domain
            Object responsePayload = Map.of(
                    "source", "SERVER", // Flag để tránh infinite loop - Server sẽ skip message của chính nó
                    "request", MqttCommandStatus.REQUEST_STATUS,
                    "accountCode", (accountCode.isEmpty() || accountCode.equals("")) ? "UNKNOWN_ACCOUNT_CODE" : accountCode,
                    "deviceCode", (deviceCode.isEmpty() || deviceCode.equals("")) ? "UNKNOWN_DEVIDE_CODE" : deviceCode,
                    "sensorCode", (sensorCode.isEmpty() || sensorCode.equals("")) ? "UNKNOWN_SENSOR_CODE" : sensorCode,
                    "timestamp", AppDateTime.nowUtc7().toString()
            );
            String responsePayloadStr = objectMapper.writeValueAsString(responsePayload);

            CompletableFuture.runAsync(() -> {
                DomainResponseSyncService.DomainResponseAwaitResult result = domainResponseSyncService.publishAndAwaitDomainResponse(
                        accountCode,
                        deviceCode,
                        sensorCode,
                        requestTopic,
                        responseTopic,
                        responsePayloadStr,
                        DomainResponseSyncService.DomainRequestType.STATUS
                );

                if (result.isBusy()) {
                    log.warn("Request-status skipped because there is already a pending request on topic: {}", responseTopic);                } else if (result.isSuperseded()) {
                    log.debug("Request-status superseded by a command for topic: {}", responseTopic);

                } else if (result.isTimeout()) {
                    log.warn("Request-status timeout for topic: {}", responseTopic);
                } else if (!result.isSuccess()) {
                    log.error("Request-status failed for topic {}: {}", responseTopic, result.getErrorMessage());
                }
            });

        } catch (Exception e) {
            log.error("Error publishing response", e);
        }

    }


    // ============================================
    // Handle RESPONSE STATUS từ GATEWAY
    // Topic: /account/{account_id}/device/{device_id}/sensor/{sensor_id}/response-status
    // ============================================
    public void handleResponseStatus(String topic, String payload) {
        TopicContext topicContext = parseSensorTopic(topic);
        if (topicContext == null) {
            log.warn("Invalid response-status topic format: {}", topic);
            return;
        }

        String accountCode = topicContext.accountCode;
        String sensorCode = topicContext.sensorCode;
        String deviceCode = topicContext.deviceCode;

        log.info(
                "Sensor Response Status | Account={} | Device={} | Sensor={} | Payload={}",
                accountCode,
                deviceCode,
                sensorCode,
                payload
        );

        // ============================================
        // CHECK FIRST: Skip message do chính Server publish để tránh infinite loop
        // PHẢI check TRƯỚC khi signal future và xử lý pump data
        // ============================================
        if (isServerSource(payload)) {
            log.debug("Skipping self-published message on response-status topic");
            return;
        }

        DomainResponseSyncService.DomainResponseSignalResult signalResult = domainResponseSyncService.signalDomainResponse(topic, payload);
        String requestTopic = signalResult.isMatched()
                ? signalResult.getRequestTopic()
                : String.format("account/%s/device/%s/sensor/%s/request-status", accountCode, deviceCode, sensorCode);

        if (signalResult.isMatched()) {
            log.info("Domain response received and signaled for topic: {}", topic);
        } else {
            log.info("Processing unsolicited response-status (no pending request) | topic={}", topic);
        }

        // TODO: SAVE DB RESPONSE FROM GATEWAY
        /**
         * PAYLOAD EXAMPLE:
         * "data": {
         *       "action": "TURN_OFF",
         *       "mode": 0,
         *       "schedule": {
         *       "startTime": "2026-03-23T03:03",
         *       "endTime": "2026-03-23T08:03",
         *       "duration_minutes": 0,
         *       "repeat_cycle": 0
         *     }
         * */
        // First, find PUMP
        PumpDtoResponse pumpDtoResponse = pumpService.findByCodePump(sensorCode);
        if (pumpDtoResponse != null) {
            log.info("Found pump for sensorCode {}: pumpCode={}", sensorCode, pumpDtoResponse.getCodePump());
            // Parse payload để lấy thông tin lịch tưới và cập nhật vào pump
            try {
                JsonNode rootNode = objectMapper.readTree(payload);
                JsonNode dataNode = rootNode.get("data");
                if (dataNode == null || dataNode.isNull()) {
                    log.debug("Skipping pump update because response payload has no 'data' node for sensorCode {}", sensorCode);
                } else {
                    log.info("Parsed data node from payload: {}", dataNode.toString());
                    JsonNode scheduleNode = dataNode.get("schedule");

                    // Save to DB here
                    PumpDtoRequest newPumpData = new PumpDtoRequest();
                    newPumpData.setPumpMode(dataNode.has("mode") && dataNode.get("mode").asBoolean());
                    newPumpData.setStartTime(parseNullableDateTime(scheduleNode, "startTime"));
                    newPumpData.setEndTime(parseNullableDateTime(scheduleNode, "endTime"));
                    newPumpData.setIdDomain(deviceCode);
                    newPumpData.setPumpName(pumpDtoResponse.getPumpName());
                    newPumpData.setIsActive(dataNode.has("action") && dataNode.get("action").asText().equals("TURN_ON"));
                    newPumpData.setCodeIotPump(pumpDtoResponse.getCodeIotPump());

                    pumpService.updatePump(pumpDtoResponse.getIdPump(), newPumpData);
                    log.info("Pump updated successfully for sensorCode {}: pumpCode={}", sensorCode, pumpDtoResponse.getCodePump());
                }

            } catch (Exception e) {
                log.error("Error parsing pump response payload for sensorCode {}: {}", sensorCode, e.getMessage(), e);
            }

        } else {
            log.warn("No pump found for sensorCode {}", sensorCode);
        }

        // TRẢ LÊN CHO MOBILE/ WEB (account/{accountId}/device/{deviceId}/sensor/{sensorId}/request-status)
        try {

            // First: Parse payload để lấy dữ liệu trả về từ Sensor, sau đó lưu vào DB hoặc xử lý theo logic nghiệp vụ
            /**
             * PAYLOAD NEED:
             * {
             *   "data":{
             *     "isOnline": true,
             *     "battery": 82,
             *     "status": true // true: is working/schedule now, false: not working/schedule now
             *   }
             * }
             * */
            log.info(payload);

            // Nếu payload rỗng hoặc null, bỏ qua không xử lý để tránh lỗi => Trả về MOBILE/WEB với sensor đã gặp vấn đề
            if (payload == null || payload.isEmpty()) {

                Object responsePayload = Map.of(
                        "source", "SERVER", // Flag để tránh infinite loop
                        "response", MqttCommandStatus.RESPONSE_STATUS,
                        "accountCode", (accountCode.isEmpty() || accountCode.equals("")) ? "UNKNOWN_ACCOUNT_CODE" : accountCode,
                        "deviceCode", (deviceCode.isEmpty() || deviceCode.equals("")) ? "UNKNOWN_DEVIDE_CODE" : deviceCode,
                        "sensorCode", (sensorCode.isEmpty() || sensorCode.equals("")) ? "UNKNOWN_SENSOR_CODE" : sensorCode,
                        "data", (Object) null,
                        "timestamp", AppDateTime.nowUtc7().toString(),
                        "error", "DOMAIN OR SERVER IS ERROR, PLEASE CHECK GATEWAY CONNECTION OR CONTACT SUPPORT",
                        // Trả về trạng thái cho tình trạng kết nối gateway
                        "statusGateway", MqttCommandStatus.DOMAIN_UNDEFINED
                );

                /**
                 * RESPONSE ERROR EXAMPLE:
                 *   {
                 *     "response": "RESPONSE_STATUS",
                 *     "accountCode": "US$1765705990724$13",
                 *     "deviceCode": "DM$1765705990724$13",
                 *     "sensorCode": "DM$1765705990724$13$002",
                 *     "data": null,
                 *     "timestamp": "2026-03-11T23:07:15.512",
                 *     "error": "Sensor response is null or error",
                 *     "statusGateway": "DOMAIN_UNDEFINED"
                 *   }
                 */
                mqttPublisherService.publish(
                        requestTopic,
                        objectMapper.writeValueAsString(responsePayload),
                        1
                );
                return; // IMPORTANT: Phải return để không chạy xuống success case
            }

            JsonNode parsedPayload = objectMapper.readTree(payload);
            if (parsedPayload.has("action") && !parsedPayload.has("data") && !parsedPayload.has("response")) {
                log.warn("Ignoring command-like payload on response-status topic: {}", topic);
                publishInvalidResponse(requestTopic, accountCode, deviceCode, sensorCode, "INVALID_RESPONSE_PAYLOAD: missing 'data' object from Domain response.");
                return;
            }

            /**
             *          RESPONSE SUCCESS EXAMPLE:
             *              {
             *                  "response": "RESPONSE_STATUS",
             *                  "accountCode": "US$1765705990724$13",
             *                  "deviceCode": "DM$1765705990724$13",
             *                  "sensorCode": "DM$1765705990724$13$002",
             *                  data:{
             *                      "isOnline": true,
             *                      "battery": 82,
             *                      "status": true // true: is working/schedule now, false: not working/schedule now
             *                      schedule:{
             *                          "startTime": "2026-03-12T08:00:00",
             *                          "endTime": "2026-03-12T18:00:00",
             *                          "action": "TURN_ON"
             *                      }
             *                  }
             *                  "timestamp": "2026-03-11T23:07:15.512",
             *                  "statusGateway": "DOMAIN_WORKING"
             *              }
             * */
            Object responsePayload = Map.of(
                    "source", "SERVER", // Flag để tránh infinite loop
                    "response", MqttCommandStatus.RESPONSE_STATUS,
                    "accountCode", (accountCode.isEmpty() || accountCode.equals("")) ? "UNKNOWN_ACCOUNT_CODE" : accountCode,
                    "deviceCode", (deviceCode.isEmpty() || deviceCode.equals("")) ? "UNKNOWN_DEVIDE_CODE" : deviceCode,
                    "sensorCode", (sensorCode.isEmpty() || sensorCode.equals("")) ? "UNKNOWN_SENSOR_CODE" : sensorCode,
                    "data", parsedPayload, // Parse thành JsonNode để giữ nguyên cấu trúc JSON
                    "timestamp", AppDateTime.nowUtc7().toString(),
                    // Trả về trạng thái cho tình trạng kết nối gateway
                    "statusGateway", MqttCommandStatus.DOMAIN_WORKING
            );

            mqttPublisherService.publish(
                    requestTopic,
                    objectMapper.writeValueAsString(responsePayload),
                    1
            );

        } catch (Exception e) {
            log.error("Error publishing response", e);
        }
    }

    private TopicContext parseSensorTopic(String topic) {
        String[] parts = topic.split("/");
        if (parts.length != 7) {
            return null;
        }
        return new TopicContext(parts[1], parts[3], parts[5]);
    }

    private boolean isServerSource(String payload) {
        try {
            JsonNode sourceCheck = objectMapper.readTree(payload);
            return sourceCheck.has("source") && "SERVER".equals(sourceCheck.get("source").asText());
        } catch (Exception ignored) {
            return false;
        }
    }

    private void publishInvalidResponse(String requestTopic, String accountCode, String deviceCode, String sensorCode, String reason) {
        try {
            Map<String, Object> errorPayload = new HashMap<>();
            errorPayload.put("source", "SERVER");
            errorPayload.put("response", MqttCommandStatus.RESPONSE_STATUS.name());
            errorPayload.put("accountCode", accountCode);
            errorPayload.put("deviceCode", deviceCode);
            errorPayload.put("sensorCode", sensorCode);
            errorPayload.put("data", null);
            errorPayload.put("timestamp", AppDateTime.nowUtc7().toString());
            errorPayload.put("error", reason);
            errorPayload.put("statusGateway", MqttCommandStatus.DOMAIN_UNDEFINED.name());

            mqttPublisherService.publish(requestTopic, objectMapper.writeValueAsString(errorPayload), 1);
        } catch (Exception e) {
            log.error("Error publishing invalid response", e);
        }
    }

    private LocalDateTime parseNullableDateTime(JsonNode scheduleNode, String fieldName) {
        if (scheduleNode == null || scheduleNode.isNull() || !scheduleNode.has(fieldName)) {
            return null;
        }

        JsonNode dateNode = scheduleNode.get(fieldName);
        if (dateNode == null || dateNode.isNull()) {
            return null;
        }

        String dateValue = dateNode.asText();
        if (dateValue == null || dateValue.trim().isEmpty() || "null".equalsIgnoreCase(dateValue.trim())) {
            return null;
        }

        try {
            return LocalDateTime.parse(dateValue.trim());
        } catch (Exception e) {
            log.warn("Invalid datetime format for schedule.{}: {}", fieldName, dateValue);
            return null;
        }
    }

    private static class TopicContext {
        private final String accountCode;
        private final String deviceCode;
        private final String sensorCode;

        private TopicContext(String accountCode, String deviceCode, String sensorCode) {
            this.accountCode = accountCode;
            this.deviceCode = deviceCode;
            this.sensorCode = sensorCode;
        }
    }

    public void handleConnectStatus(String topic, String payload) {
        try {
            // Extract parameters từ topic
            // Format: /account/+/device/+/status
            String[] parts = topic.split("/");
            if (parts.length == 5) {
                String accountCode = parts[1];
                String deviceCode = parts[3];

                boolean matchedPendingHeartbeat = deviceStatusSyncService.signalStatusResponse(topic, payload);
                if (matchedPendingHeartbeat) {
                    log.debug("Heartbeat waiter matched for topic: {}", topic);
                }

                log.info(
                        "Sensor Data | Account={} | Device={} | Sensor={} | Payload={}",
                        accountCode, deviceCode, payload
                );
                /**
                 * Flows:
                 * Domain tự publish sau n phút
                 * STEP 1: Lưu DB lịch sử trạng thái kết nối của Gateway
                 * STEP 2: Bắn cờ lên cho Mobile/Web để cập nhật trạng thái kết nối của Gateway
                 * PAYLOAD:
                 * {
                 *  "deviceCode": "DM$1765705990724$13",
                 *  "isOnline": 1, // 1: online, 0: offline
                 *  "timestamp": "2026-03-11T23:07:15.512"
                 * }
                 * */

                gatewayStatusService.markOnline(accountCode, deviceCode);

                MqttCommand mqttCommand = new MqttCommand();
                mqttCommand.setUserCode(accountCode);
                mqttCommand.setCodeIotDomain(deviceCode);
                mqttCommand.setPayload(payload);
                mqttCommand.setAction(MqttCommandAction.DOMAIN_STATUS);
                mqttCommand.setStatus(MqttCommandStatus.CREATED);
                mqttCommand.setMqttTopic(topic);
                mqttCommand.setSentAt(AppDateTime.nowUtc7());
                mqttCommand.setCreatedDay(AppDateTime.nowUtc7());
                mqttCommand.setUpdatedDay(AppDateTime.nowUtc7());
                mqttCommandService.insertMqttCommand(mqttCommand);
            } else {
                log.warn("Invalid sensor data topic format: {}", topic);
            }
        } catch (Exception e) {
            log.error("Error while handling sensor data topic: {}", topic, e);
        }
    }


    /**
     * Parse JSON payload và lưu dữ liệu vào sensor_history
     * Payload format:
     * {
     * "sensor_id": "DM$1765705990724$13$002",
     * "data": {
     * "soil_temp": 26.3,
     * "soil_hum": 67,
     * "ph": 6.4,
     * "ec": 1.15,
     * "n": 12,
     * "p": 12,
     * "k": 12,
     * "air_temp": 30.1,
     * "air_hum": 72
     * },
     * "battery": 82,
     * "rssi": -75,
     * status: 1, // 1: online, 0: offline
     * }
     */
    private int saveSensorHistory(String sensorCode, String payload) {
        try {
            // Tìm sensor theo sensorCode
            Sensor sensor = sensorMapper.findBySensorCode(sensorCode);
            if (sensor == null) {
                log.warn("Sensor not found with code: {}", sensorCode);
                return 0;
            }

            // Parse JSON payload
            JsonNode rootNode = objectMapper.readTree(payload);
            JsonNode dataNode = rootNode.get("data");

            if (dataNode == null) {
                log.warn("Data node not found in payload for sensor: {}", sensorCode);
                return 0;
            }

            // Lấy các giá trị từ payload
            double soilTemp = getDoubleValue(dataNode, "soil_temp", 0.0);
            double soilHum = getDoubleValue(dataNode, "soil_hum", 0.0);
            double ph = getDoubleValue(dataNode, "ph", 0.0);
            double ec = getDoubleValue(dataNode, "ec", 0.0);
            double n = getDoubleValue(dataNode, "n", 0.0);
            double p = getDoubleValue(dataNode, "p", 0.0);
            double k = getDoubleValue(dataNode, "k", 0.0);
            double airTemp = getDoubleValue(dataNode, "air_temp", 0.0);
            double airHum = getDoubleValue(dataNode, "air_hum", 0.0);
            int battery = getIntValue(rootNode, "battery", 0);
            int status = getIntValue(rootNode, "status", 0);

            // Tạo SensorHistory entity
            SensorHistory sensorHistory = SensorHistory.builder()
                    .sensorId(sensor.getSensorId())
                    .landPlotId(sensor.getLandPlotId() != null ? sensor.getLandPlotId() : 0)
                    .domainId(sensor.getDomainId() != null ? sensor.getDomainId() : 0)
                    .recordAt(AppDateTime.nowUtc7())
                    .quality(determineQuality(soilTemp, soilHum, ph))
                    .soilEc(ec)
                    .soilMoisture(soilHum)
                    .soilTemperature(soilTemp)
                    .soilPh(ph)
                    .nito(n)
                    .photpho(p)
                    .kali(k)
                    .batteryLevel(battery)
                    .airTemperature(airTemp)
                    .airHumidity(airHum)
                    .thresholdSoilEcMax(sensor.getThresholdSoilEcMax())
                    .thresholdSoilEcMin(sensor.getThresholdSoilEcMin())
                    .thresholdSoilMoistureMax(sensor.getThresholdSoilMoistureMax())
                    .thresholdSoilMoistureMin(sensor.getThresholdSoilMoistureMin())
                    .thresholdSoilTemperatureMax(sensor.getThresholdSoilTemperatureMax())
                    .thresholdSoilTemperatureMin(sensor.getThresholdSoilTemperatureMin())
                    .thresholdSoilPhMax(sensor.getThresholdSoilPhMax())
                    .thresholdSoilPhMin(sensor.getThresholdSoilPhMin())
                    .thresholdNitoMax(sensor.getThresholdNitoMax())
                    .thresholdNitoMin(sensor.getThresholdNitoMin())
                    .thresholdPhotphoMax(sensor.getThresholdPhotphoMax())
                    .thresholdPhotphoMin(sensor.getThresholdPhotphoMin())
                    .thresholdKaliMax(sensor.getThresholdKaliMax())
                    .thresholdKaliMin(sensor.getThresholdKaliMin())
                    .thresholdBatteryLevelMax(sensor.getThresholdBatteryLevelMax())
                    .thresholdBatteryLevelMin(sensor.getThresholdBatteryLevelMin())
                    .thresholdAirTemperatureMax(sensor.getThresholdAirTemperatureMax())
                    .thresholdAirTemperatureMin(sensor.getThresholdAirTemperatureMin())
                    .thresholdAirHumidityMax(sensor.getThresholdAirHumidityMax())
                    .thresholdAirHumidityMin(sensor.getThresholdAirHumidityMin())
                    .status(status == 1 ? true : false) // Chuyển đổi status từ int sang boolean (1: online/active, 0: offline/inactive)
                    .build();

            // Set default fields
            LocalDateTime now = AppDateTime.nowUtc7();
            sensorHistory.setCreatedAt(now);
            sensorHistory.setUpdatedAt(now);

            // Lưu vào database
            int result = sensorHistoryMapper.insert(sensorHistory);
            if (result > 0) {
                log.info("Sensor history saved successfully for sensor: {}", sensorCode);
                return 1;
            } else {
                log.warn("Failed to save sensor history for sensor: {}", sensorCode);
                return 0;
            }

        } catch (Exception e) {
            log.error("Error saving sensor history for sensor: {} - {}", sensorCode, e.getMessage(), e);
            return 0;
        }
    }


    /**
     * =====================================
     * SUPER NOTICE: MUST NOT FIX ANY BELOW
     * =====================================
     * */

    /**
     * Lấy giá trị double từ JsonNode, trả về giá trị mặc định nếu không tồn tại
     */
    private double getDoubleValue(JsonNode node, String fieldName, double defaultValue) {
        JsonNode fieldNode = node.get(fieldName);
        return fieldNode != null && !fieldNode.isNull() ? fieldNode.asDouble(defaultValue) : defaultValue;
    }

    /**
     * Lấy giá trị int từ JsonNode, trả về giá trị mặc định nếu không tồn tại
     */
    private int getIntValue(JsonNode node, String fieldName, int defaultValue) {
        JsonNode fieldNode = node.get(fieldName);
        return fieldNode != null && !fieldNode.isNull() ? fieldNode.asInt(defaultValue) : defaultValue;
    }

    /**
     * Xác định chất lượng dựa trên các thông số đất
     */
    private String determineQuality(double soilTemp, double soilHum, double ph) {
        // Logic đơn giản để xác định chất lượng
        // Có thể customize theo yêu cầu business
        if (ph >= 6.0 && ph <= 7.0 && soilHum >= 40 && soilHum <= 80 && soilTemp >= 20 && soilTemp <= 35) {
            return "GOOD";
        } else if (ph >= 5.5 && ph <= 7.5 && soilHum >= 30 && soilHum <= 90) {
            return "NORMAL";
        } else {
            return "BAD";
        }
    }

}
