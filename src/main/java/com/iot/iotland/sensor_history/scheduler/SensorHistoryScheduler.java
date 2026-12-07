package com.iot.iotland.sensor_history.scheduler;

import java.util.Arrays;
import java.util.List;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.iot.iotland.sensor_history.service.SensorHistoryRestTemplate;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class SensorHistoryScheduler {
    private final SensorHistoryRestTemplate sensorHistoryRestTemplate;

    @Scheduled(fixedRate = 30000) // 1 phút = 60 000
public void scheduleSensorFetch() {
    List<Integer> externalIds = Arrays.asList(
        137159, 137160, 137161, 137162, 137163, 
        137164, 137165, 137166, 137167
    );

    // gọi fetchAndSave 1 lần, truyền nguyên list
    sensorHistoryRestTemplate.fetchAndSave(externalIds);
}
}
