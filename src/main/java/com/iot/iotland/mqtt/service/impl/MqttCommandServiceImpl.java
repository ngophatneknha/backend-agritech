package com.iot.iotland.mqtt.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.iot.iotland.common.utils.AppDateTime;
import com.iot.iotland.mqtt.constant.MqttCommandAction;
import com.iot.iotland.mqtt.constant.MqttCommandStatus;
import com.iot.iotland.mqtt.entity.MqttCommand;
import com.iot.iotland.mqtt.entity.MqttCommandRequest;
import com.iot.iotland.mqtt.entity.Schedule;
import com.iot.iotland.mqtt.mapper.MqttCommandMapper;
import com.iot.iotland.mqtt.service.DomainResponseSyncService;
import com.iot.iotland.mqtt.service.MqttCommandService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class MqttCommandServiceImpl implements MqttCommandService {

    private final MqttCommandMapper mqttCommandMapper;
    private final DomainResponseSyncService domainResponseSyncService;
    private final ObjectMapper objectMapper;

    @Override
    public int insertMqttCommand(MqttCommand mqttCommand) {
        try {
            int result = mqttCommandMapper.insertNewMqttCommand(mqttCommand);
            if (result > 0) {
                return result;
            }
            return 0;
        } catch (Exception e) {
            log.error("Có lỗi khi lưu record từ mqtt client");
            log.error(e.getMessage());
            log.error(ExceptionUtils.getStackTrace(e));
            return 0;
//            throw new RuntimeException(e);
        }
    }

    @Override
    public int updateMqttCommand(MqttCommand mqttCommand) {
        try {
            return mqttCommandMapper.update(mqttCommand);
        } catch (Exception e) {
            log.error("Có lỗi khi cập nhật record mqtt command", e);
            return 0;
        }
    }

    @Override
    public ResponseEntity hanleCommandRequest(String accountId, String deviceId, String sensorId, MqttCommandRequest request) {
        /**
         * TECHNICAL
         * STEP 1: Parse request body thành JSON string
         * STEP 2: Publish command đến topic tương ứng
         * STEP 3: Lưu command vào database
         * */
        String topic = String.format("account/%s/device/%s/sensor/%s/command",
                accountId, deviceId, sensorId);
        String requestStatusTopic = String.format("account/%s/device/%s/sensor/%s/request-status",
                accountId, deviceId, sensorId);

        try {
            // nếu FE không truyền sensorId
            if (request.getSensorId() == null || request.getSensorId().isEmpty()) {
                request.setSensorId(sensorId);
            }

            // parse command
            Integer mode = request.getCommand().getMode();
            Integer control = request.getCommand().getControl();

            Schedule schedule = request.getCommand().getSchedule();

            String startTime = null;
            String endTime = null;
            Integer duration = null;
            Integer repeat = null;

            if (schedule != null) {
                startTime = schedule.getStartTime();
                endTime = schedule.getEndTime();
                duration = schedule.getDurationMinutes();
                repeat = schedule.getRepeatCycle();

                if (mode != null && mode == 1 && (
                        startTime == null || startTime.isBlank() ||
                        endTime == null || endTime.isBlank() ||
                        duration == null || duration < 1 ||
                        repeat == null || repeat != 1
                )) {
                    return ResponseEntity.badRequest().body(Map.of(
                            "success", false,
                            "error", "INVALID_SCHEDULE: automatic pump schedules require startTime, endTime, duration_minutes >= 1 and repeat_cycle = 1."
                    ));
                }
            } else {
                // nếu không có schedule thì mặc định là manual, không lặp lại
                mode = 0;
                repeat = 0;
                schedule = new Schedule();
                schedule.setStartTime(null);
                schedule.setEndTime(null);
                schedule.setDurationMinutes(duration);
                schedule.setRepeatCycle(repeat);
                request.getCommand().setSchedule(schedule);
            }

            // convert JSON
            String payload = objectMapper.writeValueAsString(request);

            DomainResponseSyncService.DomainResponseAwaitResult awaitResult = domainResponseSyncService.publishAndAwaitDomainResponse(
                    accountId,
                    deviceId,
                    sensorId,
                    requestStatusTopic,
                    topic,
                    payload
            );

            if (awaitResult.isBusy()) {
                return ResponseEntity.status(409).body(Map.of(
                        "success", false,
                        "error", "REQUEST_BUSY: Previous request is still pending for this sensor.",
                        "topic", topic
                ));
            }

            if (awaitResult.isTimeout()) {
                return ResponseEntity.status(504).body(Map.of(
                        "success", false,
                        "error", "Không có kết nối với Vùng trồng ! Liên hệ với bộ phận hỗ trợ để được hỗ trợ.",
                        "topic", topic,
                        "responseTopic", awaitResult.getResponseTopic()
                ));
            }

            if (!awaitResult.isSuccess()) {
                return ResponseEntity.internalServerError().body(Map.of(
                        "success", false,
                        "error", "COMMAND_FAILED: " + awaitResult.getErrorMessage(),
                        "topic", topic
                ));
            }

            log.info("Command acknowledged by domain on topic [{}]", awaitResult.getResponseTopic());

            // xác định action
            MqttCommandAction action;

            if (mode == 0) {
                action = control == 1 ? MqttCommandAction.TURN_ON : MqttCommandAction.TURN_OFF;
            } else {
                action = MqttCommandAction.SET_SCHEDULE;
            }


            LocalDateTime now = AppDateTime.nowUtc7();

            MqttCommand mqttCommand = MqttCommand.builder()
                    .commandId(UUID.randomUUID().toString())
                    .userCode(accountId)
                    .codeIotDomain(deviceId)
                    .codeIotPump(sensorId)
                    .sensorCode(sensorId)
                    .action(action)
                    .payload(payload)
                    .status(MqttCommandStatus.SENT)
                    .mqttTopic(topic)
                    .qos(1)
                    .retryCount(0)
                    .maxRetry(3)
                    .createdDay(now)
                    .sentAt(now)
                    .ackAt(startTime != null ? LocalDateTime.parse(startTime) : null)
                    .completedAt(endTime != null ? LocalDateTime.parse(endTime) : null)
                    .duration(duration)
                    .maxRetry(repeat)
                    .build();

            int savedMqttCommand = insertMqttCommand(mqttCommand);
            if (savedMqttCommand == 0) {
                log.error("Failed to save MQTT command to database");
                return ResponseEntity.internalServerError().body(Map.of(
                        "success", false,
                        "error", "Có lôi khi lưu lệnh vào dữ liệu",
                        "topic", topic,
                        "payload", request
                ));
            }

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Lệnh điều khiển thành công và đã nhận phản hồi từ Domain.",
                    "topic", topic,
                    "payload", request,
                    "responseTopic", awaitResult.getResponseTopic(),
                    "domainResponse", awaitResult.getDomainPayload()
            ));
        } catch (Exception e) {
            log.error("Đã có lỗi xảy ra khi điều khiển cảm biến!", e);
            return ResponseEntity.internalServerError().body(Map.of(
                    "success", false,
                    "error", e.getMessage()
            ));
        }
    }
}
