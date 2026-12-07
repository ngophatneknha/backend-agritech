package com.iot.iotland.sensor.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.iot.iotland.common.utils.IoTCodeGenerator;
import com.iot.iotland.sensor.entity.Sensor;
import com.iot.iotland.sensor.mapper.SensorMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class SensorCodeUpdateService {

    private final SensorMapper sensorMapper;
    private final IoTCodeGenerator codeGenerator;

    @Transactional
    public void updateAllSensorCodes(boolean forceAll) {
        List<Sensor> sensors = forceAll ? sensorMapper.findAll() : sensorMapper.findWithoutCode();
        int updated = 0;
        for (Sensor sensor : sensors) {
            // đảm bảo có createdAt để đồng bộ với format nếu cần
            if (sensor.getCreatedAt() == null) {
                sensor.setCreatedAt(LocalDateTime.now());
            }
            // Update: use userId instead of domainId for new format
            String code = codeGenerator.generateSensorCodeWithCurrentTime(sensor.getUserId());
            sensorMapper.updateCode(sensor.getSensorId(), code);
            updated++;
        }
        log.info("Sensor codes updated: {} records", updated);
    }
}


