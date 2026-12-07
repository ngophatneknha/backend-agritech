package com.iot.iotland.mqtt.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class MqttCommandRequest {
    //     Example payload:
//     {
//         "sensorId": "DM$1765705990724$13$002",
//         "command": {
//              "mode": 1,     // 0: manual, 1: auto
//              "control": 0   // 0: OFF, 1: ON
//
//         Nếu chọn auto (mode: 1) thì phải thêm lịch bơm
//              "schedule": {
//                  "startTime": "2024-11-23T08:00:00", // time
//                  "endTime": "2024-11-23T18:00:00"    // time
//                  "duration_minutes": 30              // Số phút bơm mỗi lần (int)
//                  "repeat_cycle": 2                   // Số lần lặp lại trong ngày (int)
//              }
//          }
//     }
    private String sensorId;
    private Command command;
}
