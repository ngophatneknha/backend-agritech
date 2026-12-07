package com.iot.iotland.sensor_history.controller.api;

import java.time.LocalDate;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.iot.iotland.sensor_history.dto.response.SensorHistoryDtoResponse;
import com.iot.iotland.sensor_history.service.SensorHistoryRestTemplate;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/sensors")
@RequiredArgsConstructor
public class SensorHistoryController {

    private final SensorHistoryRestTemplate service;

    @GetMapping("/history")
    public ResponseEntity<List<SensorHistoryDtoResponse>> getHistory(
            @RequestParam String start,
            @RequestParam String end,
            @RequestParam(required = false) Integer sensorId
    ) {
        LocalDate startDate = LocalDate.parse(start);
        LocalDate endDate = LocalDate.parse(end);
        return ResponseEntity.ok(service.getHistory(startDate, endDate, sensorId));
    }
}
