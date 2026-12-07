package com.iot.iotland.mqtt;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.iot.iotland.common.utils.AppDateTime;
import com.iot.iotland.mqtt.constant.MqttCommandAction;
import com.iot.iotland.mqtt.constant.MqttCommandStatus;
import com.iot.iotland.mqtt.entity.DomainUserDevicePair;
import com.iot.iotland.mqtt.entity.MqttCommand;
import com.iot.iotland.mqtt.mapper.DomainHeartbeatMapper;
import com.iot.iotland.mqtt.service.DeviceStatusSyncService;
import com.iot.iotland.mqtt.service.GatewayStatusService;
import com.iot.iotland.mqtt.service.MqttCommandService;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.ThreadPoolExecutor;

@Slf4j
@Component
public class MqttDeviceStatusScheduler {

    private final DomainHeartbeatMapper domainHeartbeatMapper;
    private final DeviceStatusSyncService deviceStatusSyncService;
    private final MqttCommandService mqttCommandService;
    private final MqttPublisherService mqttPublisherService;
    private final ObjectMapper objectMapper;
    private final GatewayStatusService gatewayStatusService;

    @Value("${mqtt.heartbeat.enabled:true}")
    private boolean heartbeatEnabled;

    @Value("${mqtt.heartbeat.interval-seconds:30}")
    private long heartbeatIntervalSeconds;

    @Value("${mqtt.heartbeat.response-timeout-seconds:5}")
    private int responseTimeoutSeconds;

    @Value("${mqtt.heartbeat.retry-count:3}")
    private int retryCount;

    @Value("${mqtt.heartbeat.retry-delay-seconds:2}")
    private long retryDelaySeconds;

    @Value("${mqtt.heartbeat.worker-threads:8}")
    private int workerThreads;

    @Value("${mqtt.heartbeat.target-account-code:}")
    private String targetAccountCode;

    @Value("${mqtt.heartbeat.target-device-code:}")
    private String targetDeviceCode;

    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
    private ThreadPoolExecutor heartbeatWorkerPool;

    public MqttDeviceStatusScheduler(
            DomainHeartbeatMapper domainHeartbeatMapper,
            DeviceStatusSyncService deviceStatusSyncService,
            MqttCommandService mqttCommandService,
            MqttPublisherService mqttPublisherService,
            ObjectMapper objectMapper,
            GatewayStatusService gatewayStatusService
    ) {
        this.domainHeartbeatMapper = domainHeartbeatMapper;
        this.deviceStatusSyncService = deviceStatusSyncService;
        this.mqttCommandService = mqttCommandService;
        this.mqttPublisherService = mqttPublisherService;
        this.objectMapper = objectMapper;
        this.gatewayStatusService = gatewayStatusService;
    }

    @PostConstruct
    public void init() {
        if (!heartbeatEnabled) {
            log.info("MQTT heartbeat scheduler is disabled");
            return;
        }

        int poolSize = Math.max(1, workerThreads);
        heartbeatWorkerPool = (ThreadPoolExecutor) Executors.newFixedThreadPool(poolSize);

        log.info(
                "MQTT heartbeat scheduler started | interval={}s | timeout={}s | retry={} | retryDelay={}s | workerThreads={}",
                heartbeatIntervalSeconds,
                responseTimeoutSeconds,
                retryCount,
                retryDelaySeconds,
                poolSize
        );

        scheduler.scheduleWithFixedDelay(
                this::runHeartbeatSafely,
                heartbeatIntervalSeconds,
                heartbeatIntervalSeconds,
                TimeUnit.SECONDS
        );
    }

    @PreDestroy
    public void shutdown() {
        scheduler.shutdownNow();
        if (heartbeatWorkerPool != null) {
            heartbeatWorkerPool.shutdownNow();
        }
    }

    public void requestCheck(String accountCode, String deviceCode) {
        if (isBlank(accountCode) || isBlank(deviceCode) || heartbeatWorkerPool == null) {
            return;
        }
        CompletableFuture.runAsync(() -> processOneTarget(accountCode, deviceCode), heartbeatWorkerPool)
                .exceptionally(ex -> {
                    log.error("Manual gateway check failed | account={} | device={}", accountCode, deviceCode, ex);
                    return null;
                });
    }
    private void runHeartbeatSafely() {
        try {
            List<DomainUserDevicePair> targets = domainHeartbeatMapper.findAllAccountDevicePairs();
            if (targets == null || targets.isEmpty()) {
                log.debug("MQTT heartbeat: no account/device mapping found");
                return;
            }

            List<CompletableFuture<Void>> tasks = new java.util.ArrayList<>();

            for (DomainUserDevicePair target : targets) {
                if (target == null || isBlank(target.getAccountCode()) || isBlank(target.getDeviceCode())) {
                    continue;
                }

                if (!shouldProcessTarget(target.getAccountCode(), target.getDeviceCode())) {
                    continue;
                }

                log.info("MQTT heartbeat processing target | account={} | device={}", target.getAccountCode(), target.getDeviceCode());
                CompletableFuture<Void> task = CompletableFuture.runAsync(
                        () -> processOneTarget(target.getAccountCode(), target.getDeviceCode()),
                        heartbeatWorkerPool
                ).exceptionally(ex -> {
                    log.error(
                            "Heartbeat worker failed | account={} | device={}",
                            target.getAccountCode(),
                            target.getDeviceCode(),
                            ex
                    );
                    return null;
                });
                tasks.add(task);
            }

            if (!tasks.isEmpty()) {
                CompletableFuture.allOf(tasks.toArray(new CompletableFuture[0])).join();
            }
        } catch (Exception ex) {
            log.error("MQTT heartbeat scheduler error", ex);
        }
    }

    private void processOneTarget(String accountCode, String deviceCode) {
        String requestTopic = String.format("account/%s/device/%s/req-device-status", accountCode, deviceCode);
        String responseTopic = String.format("account/%s/device/%s/device-status", accountCode, deviceCode);
        String publishTopic = String.format("account/%s/device/%s/pub-device-status", accountCode, deviceCode);

        int maxAttempt = Math.max(1, retryCount);

        for (int attempt = 1; attempt <= maxAttempt; attempt++) {
            LocalDateTime now = AppDateTime.nowUtc7();
            String requestPayload = buildRequestPayload(accountCode, deviceCode, attempt, maxAttempt, now);

            MqttCommand command = MqttCommand.builder()
                    .commandId(UUID.randomUUID().toString())
                    .userCode(accountCode)
                    .codeIotDomain(deviceCode)
                    .action(MqttCommandAction.DOMAIN_STATUS)
                    .status(MqttCommandStatus.SENT)
                    .payload(requestPayload)
                    .mqttTopic(requestTopic)
                    .qos(1)
                    .retryCount(attempt - 1)
                    .maxRetry(maxAttempt)
                    .duration(responseTimeoutSeconds)
                    .createdDay(now)
                    .sentAt(now)
                    .updatedDay(now)
                    .build();

            mqttCommandService.insertMqttCommand(command);

            DeviceStatusSyncService.AwaitResult awaitResult = deviceStatusSyncService.publishAndAwaitStatus(
                    requestTopic,
                    responseTopic,
                    requestPayload,
                    responseTimeoutSeconds
            );

            if (awaitResult.isSuccess()) {
                MqttCommand completed = new MqttCommand();
                completed.setId(command.getId());
                completed.setStatus(MqttCommandStatus.COMPLETED);
                completed.setResponse(awaitResult.getResponsePayload());
                completed.setRetryCount(command.getRetryCount());
                completed.setMqttTopic(command.getMqttTopic());
                completed.setQos(command.getQos());
                completed.setAckAt(AppDateTime.nowUtc7());
                completed.setCompletedAt(AppDateTime.nowUtc7());
                completed.setUpdatedDay(AppDateTime.nowUtc7());
                mqttCommandService.updateMqttCommand(completed);
                gatewayStatusService.markOnline(accountCode, deviceCode);
                return;
            }

            MqttCommand timeoutUpdate = new MqttCommand();
            timeoutUpdate.setId(command.getId());
            timeoutUpdate.setStatus(awaitResult.isBusy() ? MqttCommandStatus.FAILED : MqttCommandStatus.TIMEOUT);
            timeoutUpdate.setErrorMessage(awaitResult.getErrorMessage());
            timeoutUpdate.setRetryCount(command.getRetryCount());
            timeoutUpdate.setMqttTopic(command.getMqttTopic());
            timeoutUpdate.setQos(command.getQos());
            timeoutUpdate.setTimeoutAt(AppDateTime.nowUtc7());
            timeoutUpdate.setUpdatedDay(AppDateTime.nowUtc7());
            mqttCommandService.updateMqttCommand(timeoutUpdate);

            if (attempt < maxAttempt && retryDelaySeconds > 0) {
                try {
                    TimeUnit.SECONDS.sleep(retryDelaySeconds);
                } catch (InterruptedException interruptedException) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }
        }

        publishOfflineStatus(accountCode, deviceCode, publishTopic, maxAttempt);
    }

    private String buildRequestPayload(
            String accountCode,
            String deviceCode,
            int attempt,
            int maxAttempt,
            LocalDateTime now
    ) {
        try {
            Map<String, Object> payload = new HashMap<>();
            payload.put("source", "SERVER");
            payload.put("requestDeviceStatus", 1);
            payload.put("accountCode", accountCode);
            payload.put("deviceCode", deviceCode);
            payload.put("attempt", attempt);
            payload.put("maxAttempt", maxAttempt);
            payload.put("timestamp", now.toString());
            return objectMapper.writeValueAsString(payload);
        } catch (Exception ex) {
            log.error("Cannot build request payload for account={} device={}", accountCode, deviceCode, ex);
            return "{\"source\":\"SERVER\",\"requestDeviceStatus\":1}";
        }
    }

    private void publishOfflineStatus(String accountCode, String deviceCode, String publishTopic, int maxAttempt) {
        gatewayStatusService.markOffline(accountCode, deviceCode, maxAttempt, "NO_RESPONSE_AFTER_RETRY");

        MqttCommand failedCommand = MqttCommand.builder()
                .commandId(UUID.randomUUID().toString())
                .userCode(accountCode)
                .codeIotDomain(deviceCode)
                .action(MqttCommandAction.DOMAIN_STATUS)
                .status(MqttCommandStatus.FAILED)
                .mqttTopic(publishTopic)
                .qos(1)
                .retryCount(maxAttempt)
                .maxRetry(maxAttempt)
                .createdDay(AppDateTime.nowUtc7())
                .completedAt(AppDateTime.nowUtc7())
                .updatedDay(AppDateTime.nowUtc7())
                .errorMessage("DOMAIN_TIMEOUT_AFTER_RETRY")
                .build();
        mqttCommandService.insertMqttCommand(failedCommand);
    }
    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private boolean shouldProcessTarget(String accountCode, String deviceCode) {
        boolean hasTargetAccount = !isBlank(targetAccountCode);
        boolean hasTargetDevice = !isBlank(targetDeviceCode);

        if (!hasTargetAccount && !hasTargetDevice) {
            return true;
        }

        boolean accountMatched = !hasTargetAccount || targetAccountCode.trim().equals(accountCode);
        boolean deviceMatched = !hasTargetDevice || targetDeviceCode.trim().equals(deviceCode);
        return accountMatched && deviceMatched;
    }
}
