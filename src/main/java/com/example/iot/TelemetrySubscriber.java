package com.example.iot;

import com.example.iot.model.AlertEvent;
import com.example.iot.model.DeviceTelemetry;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.eclipse.paho.client.mqttv3.IMqttMessageListener;
import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.charset.StandardCharsets;

public class TelemetrySubscriber {
    private static final Logger log = LoggerFactory.getLogger(TelemetrySubscriber.class);

    public static void main(String[] args) throws Exception {
        String brokerUrl = env("MQTT_BROKER", "tcp://localhost:1883");
        String telemetryTopic = env("MQTT_TOPIC_TELEMETRY", "plant/siteA/line1/machineM1/telemetry");
        String alertTopic = env("MQTT_TOPIC_ALERTS", "plant/siteA/alerts");
        String clientId = "telemetry-subscriber-" + System.currentTimeMillis();

        MqttClient client = new MqttClient(brokerUrl, clientId);
        MqttConnectOptions options = new MqttConnectOptions();
        options.setAutomaticReconnect(true);
        options.setCleanSession(true);
        client.connect(options);

        RuleEngine ruleEngine = new RuleEngine();
        ObjectMapper mapper = new ObjectMapper();

        IMqttMessageListener listener = (topic, message) -> onMessage(client, mapper, ruleEngine, alertTopic, topic, message);

        client.subscribe(telemetryTopic, 1, listener);
        log.info("Subscribed to {}", telemetryTopic);

        // Keep process alive
        Thread.currentThread().join();
    }

    private static void onMessage(MqttClient client,
                                  ObjectMapper mapper,
                                  RuleEngine ruleEngine,
                                  String alertTopic,
                                  String topic,
                                  MqttMessage mqttMessage) {
        try {
            String json = new String(mqttMessage.getPayload(), StandardCharsets.UTF_8);
            DeviceTelemetry telemetry = mapper.readValue(json, DeviceTelemetry.class);
            log.info("Received telemetry from {} -> {}", topic, telemetry);

            ruleEngine.evaluate(telemetry).ifPresent(alert -> publishAlert(client, mapper, alertTopic, alert));
        } catch (Exception e) {
            log.error("Failed to process telemetry message", e);
        }
    }

    private static void publishAlert(MqttClient client, ObjectMapper mapper, String alertTopic, AlertEvent alert) {
        try {
            byte[] payload = mapper.writeValueAsString(alert).getBytes(StandardCharsets.UTF_8);
            MqttMessage message = new MqttMessage(payload);
            message.setQos(1);
            client.publish(alertTopic, message);
            log.warn("ALERT generated and published: {}", alert);
        } catch (Exception e) {
            log.error("Failed to publish alert", e);
        }
    }

    private static String env(String key, String defaultValue) {
        String value = System.getenv(key);
        return value == null || value.isBlank() ? defaultValue : value;
    }
}
