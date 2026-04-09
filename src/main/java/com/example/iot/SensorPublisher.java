package com.example.iot;

import com.example.iot.model.DeviceTelemetry;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.charset.StandardCharsets;
import java.util.Random;

public class SensorPublisher {
    private static final Logger log = LoggerFactory.getLogger(SensorPublisher.class);

    public static void main(String[] args) throws Exception {
        String brokerUrl = env("MQTT_BROKER", "tcp://localhost:1883");
        String topic = env("MQTT_TOPIC_TELEMETRY", "plant/siteA/line1/machineM1/telemetry");
        String clientId = "sensor-publisher-" + System.currentTimeMillis();

        MqttClient client = new MqttClient(brokerUrl, clientId);
        MqttConnectOptions options = new MqttConnectOptions();
        options.setAutomaticReconnect(true);
        options.setCleanSession(true);

        client.connect(options);
        log.info("Connected publisher to {}", brokerUrl);

        ObjectMapper mapper = new ObjectMapper();
        Random random = new Random();

        while (true) {
            DeviceTelemetry telemetry = new DeviceTelemetry(
                "siteA",
                "line1",
                "machineM1",
                System.currentTimeMillis(),
                65 + random.nextDouble() * 25,   // 65-90 C
                3 + random.nextDouble() * 5,     // 3-8 mm/s
                6 + random.nextDouble() * 8      // 6-14 kW
            );

            byte[] payload = mapper.writeValueAsString(telemetry).getBytes(StandardCharsets.UTF_8);
            MqttMessage message = new MqttMessage(payload);
            message.setQos(1);
            client.publish(topic, message);

            log.info("Published telemetry: {}", telemetry);
            Thread.sleep(2000);
        }
    }

    private static String env(String key, String defaultValue) {
        String value = System.getenv(key);
        return value == null || value.isBlank() ? defaultValue : value;
    }
}
