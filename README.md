# IoT / Industry 4.0 Java Sample Project

This sample demonstrates a minimal Industry 4.0 telemetry pipeline in Java:
- **SensorPublisher** simulates machine telemetry
- **TelemetrySubscriber** consumes telemetry and runs a **RuleEngine**
- Alerts are published to a dedicated MQTT alerts topic

## Architecture
1. Simulated edge sensor publishes JSON telemetry every 2 seconds
2. MQTT broker receives messages on telemetry topic
3. Subscriber parses telemetry and evaluates rule conditions
4. Alerts are emitted to alert topic with severity metadata

## Tech Stack
- Java 17
- Maven
- Eclipse Paho MQTT (`org.eclipse.paho.client.mqttv3`)
- Jackson (`jackson-databind`)
- SLF4J (`slf4j-api` + `slf4j-simple`)

## Folder Structure
- `src/main/java/com/example/iot/SensorPublisher.java`
- `src/main/java/com/example/iot/TelemetrySubscriber.java`
- `src/main/java/com/example/iot/RuleEngine.java`
- `src/main/java/com/example/iot/model/DeviceTelemetry.java`
- `src/main/java/com/example/iot/model/AlertEvent.java`

## Prerequisites
- Java 17+
- Maven 3.9+
- Homebrew (macOS) for local MQTT setup without Docker

## Install and start local MQTT (no Docker)
Use the provided script:

```bash
cd /Users/atkumkum/Downloads/projects/08-java-integration-samples/mqtt-telemetry-alerting-demo
./scripts/setup-local-mqtt.sh start
```

Useful commands:

```bash
./scripts/setup-local-mqtt.sh config
./scripts/setup-local-mqtt.sh status
./scripts/setup-local-mqtt.sh stop
./scripts/setup-local-mqtt.sh restart
./scripts/setup-local-mqtt.sh run-local
./scripts/setup-local-mqtt.sh stop-local
./scripts/setup-local-mqtt.sh logs
```

## If `brew services` fails on macOS
If you see launchctl/bootstrap errors, use fallback local mode:

```bash
./scripts/setup-local-mqtt.sh config
./scripts/setup-local-mqtt.sh run-local
```

Then validate:

```bash
./scripts/setup-local-mqtt.sh status
```

## Build
```bash
cd /Users/atkumkum/Downloads/projects/08-java-integration-samples/mqtt-telemetry-alerting-demo
mvn clean package
```

## Run Subscriber (terminal 1)
```bash
cd /Users/atkumkum/Downloads/projects/08-java-integration-samples/mqtt-telemetry-alerting-demo
mvn exec:java -Dexec.mainClass=com.example.iot.TelemetrySubscriber
```

## Run Publisher (terminal 2)
```bash
cd /Users/atkumkum/Downloads/projects/08-java-integration-samples/mqtt-telemetry-alerting-demo
mvn exec:java -Dexec.mainClass=com.example.iot.SensorPublisher
```

## Optional Environment Variables
- `MQTT_BROKER` (default: `tcp://localhost:1883`)
- `MQTT_TOPIC_TELEMETRY` (default: `plant/siteA/line1/machineM1/telemetry`)
- `MQTT_TOPIC_ALERTS` (default: `plant/siteA/alerts`)

## Example Telemetry JSON
```json
{
  "site": "siteA",
  "line": "line1",
  "machineId": "machineM1",
  "timestamp": 1711967700000,
  "temperatureC": 82.3,
  "vibrationMmS": 7.1,
  "powerKw": 12.8
}
```

## Example Alert Rule Logic
- `CRITICAL`: `temperatureC > 80` and `vibrationMmS > 6.5`
- `HIGH`: `temperatureC > 75`
- `MEDIUM`: `vibrationMmS > 5`
- `LOW`: `powerKw > 12`

## Production Extensions
- Add schema validation (Avro/JSON Schema)
- Add persistent storage (InfluxDB/TimescaleDB)
- Add dead-letter topic and idempotency keys
- Add certificate-based device auth and mTLS
- Add dashboard + CMMS integration for work-order automation
