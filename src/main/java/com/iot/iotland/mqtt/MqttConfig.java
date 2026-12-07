package com.iot.iotland.mqtt;

import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.integration.mqtt.core.DefaultMqttPahoClientFactory;
import org.springframework.integration.mqtt.core.MqttPahoClientFactory;
import org.springframework.integration.mqtt.inbound.MqttPahoMessageDrivenChannelAdapter;
import org.springframework.integration.mqtt.outbound.MqttPahoMessageHandler;
import org.springframework.integration.annotation.ServiceActivator;
import org.springframework.messaging.MessageHandler;
import org.springframework.messaging.MessageChannel;
import org.springframework.integration.channel.DirectChannel;

import lombok.extern.slf4j.Slf4j;

import java.util.UUID;

@Slf4j
@Configuration
public class MqttConfig {

    @Value("${mqtt.broker.url}")
    private String brokerUrl;

    @Value("${mqtt.broker.username:}")
    private String username;

    @Value("${mqtt.broker.password:}")
    private String password;

    @Value("${mqtt.broker.client-id}")
    private String clientId;

    @Value("${mqtt.broker.connection-timeout:30}")
    private int connectionTimeout;

    @Value("${mqtt.broker.keep-alive:60}")
    private int keepAlive;

    @Value("${mqtt.broker.clean-session:true}")
    private boolean cleanSession;

    @Value("${mqtt.broker.auto-reconnect:true}")
    private boolean autoReconnect;

    // Topic subscriptions
    @Value("${mqtt.topics.iotland-data}")
    private String iotLandDataTopic;

    @Value("${mqtt.topics.iotland-command}")
    private String iotLandCommandTopic;

    @Value("${mqtt.topics.iotland-command-status}")
    private String iotLandCommandStatusTopic;

    @Value("${mqtt.topics.iotland-response-command}")
    private String iotLandResponseCommandTopic;

    @Value("${mqtt.topics.iotland-request}")
    private String iotLandRequestTopic;

    @Value("${mqtt.topics.iotland-response}")
    private String iotLandResponseTopic;

    @Value("${mqtt.topics.iotland-req-staus}")
    private String iotLandRequestStatusTopic;

    @Value("${mqtt.topics.iotland-status}")
    private String iotLandStatusTopic;

    @Value("${mqtt.topics.iotland-pub-staus}")
    private String iotLandPubStatusTopic;

    @Value("${mqtt.topics.iotland-event-data}")
    private String iotLandEventDataTopic;


    // QoS
    @Value("${mqtt.qos.command:1}")
    private int qosCommand;

    @Value("${mqtt.qos.data:0}")
    private int qosData;

    @Value("${mqtt.qos.status:1}")
    private int qosStatus;

    @Bean
    public MqttPahoClientFactory mqttClientFactory() {
        DefaultMqttPahoClientFactory factory = new DefaultMqttPahoClientFactory();
        MqttConnectOptions options = new MqttConnectOptions();
        options.setServerURIs(new String[]{brokerUrl});
        options.setCleanSession(cleanSession);
        options.setConnectionTimeout(connectionTimeout);
        options.setKeepAliveInterval(keepAlive);
        options.setAutomaticReconnect(autoReconnect);

        // Set authentication nếu có username
        if (username != null && !username.isEmpty()) {
            options.setUserName(username);
            options.setPassword(password.toCharArray());
            log.info("MQTT connecting with user: {}", username);
        } else {
            log.info("MQTT connecting as anonymous");
        }

        factory.setConnectionOptions(options);
        log.info("MQTT Client Factory created | Broker: {} | ClientId: {}", brokerUrl, clientId);
        return factory;
    }

    // ============================================
    // OUTBOUND - Publisher
    // ============================================
    @Bean
    public MessageChannel mqttOutboundChannel() {
        return new DirectChannel();
    }

    @Bean
    @ServiceActivator(inputChannel = "mqttOutboundChannel")
    public MessageHandler mqttOutbound() {

        String randomPubClientId = clientId + "-pub-" + UUID.randomUUID();
        log.info("MQTT Outbound Channel Created | ClientId: {}", randomPubClientId);

        MqttPahoMessageHandler handler = new MqttPahoMessageHandler(
                randomPubClientId,
                mqttClientFactory()
        );
        handler.setAsync(false);
        handler.setDefaultQos(qosCommand);
        return handler;
    }

    // ============================================
    // INBOUND - Subscriber
    // ============================================
    @Bean
    public MessageChannel mqttInputChannel() {
        return new DirectChannel();
    }

    @Bean
    public MqttPahoMessageDrivenChannelAdapter mqttInbound() {
        // Subscribe tất cả topic cần lắng nghe
        String[] topics = {
                // Data topics
                iotLandDataTopic,    // Sensor data,
                iotLandEventDataTopic, // Flag event data from server to mobile

                // Command topics
                iotLandCommandTopic, // Sensor Command,
//                iotLandCommandStatusTopic, // Command Status
//                iotLandResponseCommandTopic, // Response Command

                // Status topics
                iotLandRequestTopic, // (Mobile) Request Status Topic
                iotLandResponseTopic, // (Sensor) Response Status Topic

                // Domain status
                iotLandRequestStatusTopic, // Request status from server to device
                iotLandStatusTopic, // Status from device to server
                iotLandPubStatusTopic, // Status from server to mobile
        };
        int[] qosValues = {
                // qos Data :0 Maybe miss
                // qos Command:1 must send success

                // Data topics
                qosData,
                qosData,

                // Command topics
                qosCommand,
//                qosCommand,
//                qosCommand,

                // Status topics
                qosStatus,
                qosStatus,

                // Domain status
                qosStatus,
                qosStatus,
                qosStatus
        };

        log.info("MQTT Subscribing to topics: {}", String.join(", ", topics));

        String randomSubClientId = clientId + "-sub-" + UUID.randomUUID();
        log.info("Random Sub Client Id: {}", randomSubClientId);
        MqttPahoMessageDrivenChannelAdapter adapter =
                new MqttPahoMessageDrivenChannelAdapter(
                        randomSubClientId, // Sử dụng random thay vì hard
                        mqttClientFactory(),
                        topics
                );
        adapter.setCompletionTimeout(5000);
        adapter.setConverter(new org.springframework.integration.mqtt.support.DefaultPahoMessageConverter());
        adapter.setQos(qosValues);
        adapter.setOutputChannel(mqttInputChannel());
        return adapter;
    }
}