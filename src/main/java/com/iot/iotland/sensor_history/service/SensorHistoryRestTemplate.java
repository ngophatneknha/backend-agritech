package com.iot.iotland.sensor_history.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

import com.iot.iotland.common.utils.AppDateTime;
import com.iot.iotland.sensor.entity.Sensor;
import com.iot.iotland.sensor.mapper.SensorMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.iot.iotland.sensor_history.dto.response.SensorHistoryDtoResponse;
import com.iot.iotland.sensor_history.entity.SensorHistory;
import com.iot.iotland.sensor_history.mapper.SensorHistoryMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class SensorHistoryRestTemplate {

    private final SensorHistoryMapper mapper;
    private final SensorMapper sensorMapper;
    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${external.api.token}")
    private String token; // lấy từ application.yml

    /**
     * Gọi API ngoài và lưu dữ liệu 1 sensor vào DB
     */
    public void fetchAndSave(List<Integer> sensorIds) {
        log.info("🚀 Bắt đầu fetch dữ liệu cho {} sensor", sensorIds.size());
    
        SensorHistory entityHistory = new SensorHistory();
        entityHistory.setSensorId(8);     // chỉ lưu sensorId = 1
        entityHistory.setLandPlotId(112);   // giả định
        entityHistory.setDomainId(19);     // giả định

        int r = ThreadLocalRandom.current().nextInt(100); // 0-99
            if (r < 80) {
                entityHistory.setQuality("GOOD");
            }else if(r<50){
                entityHistory.setQuality("WARNING");
            }
            else {
                entityHistory.setQuality("BAD");
            }
        entityHistory.setRecordAt(AppDateTime.nowUtc7());
        entityHistory.setCreatedAt(AppDateTime.nowUtc7());
        entityHistory.setUpdatedAt(AppDateTime.nowUtc7());
    
        for (Integer id : sensorIds) {
            String url = "https://backend.eoh.io/api/chip_manager/configs/" + id + "/current_value/";
            try {
                log.debug("Call API sensorId={} -> {}", id, url);
    
                HttpHeaders headers = new HttpHeaders();
                headers.set("Authorization", "Token " + token);
                HttpEntity<String> entity = new HttpEntity<>(headers);
    
                ResponseEntity<Map> response = restTemplate.exchange(
                        url,
                        HttpMethod.GET,
                        entity,
                        Map.class
                );
    
                if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                    Map<String, Object> body = response.getBody();
    
                    if (body.containsKey("current_value_only")) {
                        Double value = Double.valueOf(body.get("current_value_only").toString());
    
                        // mapping field vào cùng 1 entityHistory
                        switch (id) {
                            case 137159 -> entityHistory.setSoilTemperature(value);
                            case 137160 -> entityHistory.setSoilMoisture(value);
                            case 137161 -> entityHistory.setSoilPh(value);
                            case 137162 -> entityHistory.setSoilEc(value);
                            case 137163 -> entityHistory.setPhotpho(value);
                            case 137164 -> entityHistory.setNito(value);
                            case 137165 -> entityHistory.setKali(value);
                            case 137166 -> entityHistory.setAirTemperature(value);
                            case 137167 -> entityHistory.setAirHumidity(value);
                        }
    
                        log.info("Sensor {} get value={}", id, value);
                    } else {
                        log.warn("Sensor {} don't have 'current_value_only'", id);
                    }
                } else {
                    log.warn("Sensor {} return status {}", id, response.getStatusCode());
                }
            } catch (Exception e) {
                log.error("Lỗi khi fetch sensor {}: {}", id, e.getMessage(), e);
            }
        }
    
        // ✅ Insert 1 lần duy nhất sau khi đã gán đủ 7 field
        applyThresholdsFromSensor(entityHistory, sensorMapper.findById(entityHistory.getSensorId()));
        mapper.insert(entityHistory);
        log.info("💾 Đã lưu 1 record sensorId=1 với đủ dữ liệu từ {} sensors", sensorIds.size());
    }
    
    private void applyThresholdsFromSensor(SensorHistory history, Sensor sensor) {
        if (history == null || sensor == null) {
            return;
        }
        history.setThresholdSoilEcMax(sensor.getThresholdSoilEcMax());
        history.setThresholdSoilEcMin(sensor.getThresholdSoilEcMin());
        history.setThresholdSoilMoistureMax(sensor.getThresholdSoilMoistureMax());
        history.setThresholdSoilMoistureMin(sensor.getThresholdSoilMoistureMin());
        history.setThresholdSoilTemperatureMax(sensor.getThresholdSoilTemperatureMax());
        history.setThresholdSoilTemperatureMin(sensor.getThresholdSoilTemperatureMin());
        history.setThresholdSoilPhMax(sensor.getThresholdSoilPhMax());
        history.setThresholdSoilPhMin(sensor.getThresholdSoilPhMin());
        history.setThresholdNitoMax(sensor.getThresholdNitoMax());
        history.setThresholdNitoMin(sensor.getThresholdNitoMin());
        history.setThresholdPhotphoMax(sensor.getThresholdPhotphoMax());
        history.setThresholdPhotphoMin(sensor.getThresholdPhotphoMin());
        history.setThresholdKaliMax(sensor.getThresholdKaliMax());
        history.setThresholdKaliMin(sensor.getThresholdKaliMin());
        history.setThresholdBatteryLevelMax(sensor.getThresholdBatteryLevelMax());
        history.setThresholdBatteryLevelMin(sensor.getThresholdBatteryLevelMin());
        history.setThresholdAirTemperatureMax(sensor.getThresholdAirTemperatureMax());
        history.setThresholdAirTemperatureMin(sensor.getThresholdAirTemperatureMin());
        history.setThresholdAirHumidityMax(sensor.getThresholdAirHumidityMax());
        history.setThresholdAirHumidityMin(sensor.getThresholdAirHumidityMin());
    }
    

    /**
     * Lấy dữ liệu theo khoảng ngày
     */
    public List<SensorHistoryDtoResponse> getHistory(LocalDate start, LocalDate end, Integer sensorId) {
        LocalDateTime startDate = start.atStartOfDay();
        LocalDateTime endDate = end.atTime(23, 59, 59);

        log.debug("Get history sensorId={} from {} to {}", sensorId, startDate, endDate);

        return mapper.findByDateRange(startDate, endDate, sensorId);
    }
}
