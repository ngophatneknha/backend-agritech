package com.iot.iotland;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.integration.config.EnableIntegration;    

// TODO: Turn on when need dummy data + config in SensorHistoryScheduler
// @EnableScheduling
@EnableIntegration    
@SpringBootApplication
public class IotLandApplication {

    public static void main(String[] args) {
        SpringApplication.run(IotLandApplication.class, args);
    }

}
