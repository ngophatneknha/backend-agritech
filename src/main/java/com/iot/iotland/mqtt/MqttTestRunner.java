//package com.iot.iotland.mqtt;
//
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.boot.CommandLineRunner;
//import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
//import org.springframework.stereotype.Component;
//
//@Slf4j
//@Component
//@RequiredArgsConstructor
//@ConditionalOnProperty(name = "mqtt.test.enabled", havingValue = "true", matchIfMissing = false)
//public class MqttTestRunner implements CommandLineRunner {
//    private final MqttPublisherService publisher;
//
//    @Override
//    public void run(String... args) {
//        // Delay to ensure MQTT connection is established
//        try {
//            log.info("Waiting for MQTT connection...");
//            Thread.sleep(5000); // Wait 5 seconds
//
//            // Test publish command xuống Gateway
//            log.info("Publishing test message...");
//            publisher.publishCommandToGateway(
//                    "GW_TEST_001",
//                    "{\"commandId\":\"cmd_test_001\",\"action\":\"GET_STATUS\"}"
//            );
//            log.info("Test message published successfully");
//        } catch (Exception e) {
//            log.error("Failed to publish test message: {}", e.getMessage(), e);
//        }
//    }
//}
