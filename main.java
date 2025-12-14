///usr/bin/env jbang "$0" "$@" ; exit $?

//DEPS info.picocli:picocli:4.6.3
//DEPS org.eclipse.paho:org.eclipse.paho.client.mqttv3:1.2.5

import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;

import org.eclipse.paho.client.mqttv3.IMqttDeliveryToken;
import org.eclipse.paho.client.mqttv3.MqttCallback;
import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.eclipse.paho.client.mqttv3.MqttException;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;

import picocli.CommandLine;
import picocli.CommandLine.Command;

@Command(name = "cli", mixinStandardHelpOptions = true, version = "cli 0.1", description = "cli made with jbang")
class main implements Callable<Integer> {

@CommandLine.Option(
    names = {"--mqtt-host"}, 
    description = "MQTT host",
    defaultValue = "${env:MQTT_HOST:-homeassistant.local}",
    required = true
)
private String mqttHost;

@CommandLine.Option(
    names = {"--mqtt-port"}, 
    description = "MQTT port",
    defaultValue = "${env:MQTT_PORT:-1883}",
    required = true
)
private int mqttPort;

@CommandLine.Option(
    names = {"--mqtt-user"}, 
    description = "MQTT user",
    defaultValue = "${env:MQTT_USER}",
    required = true
)
private String mqttUser;

@CommandLine.Option(
    names = {"--mqtt-password"}, 
    description = "MQTT password",
    defaultValue = "${env:MQTT_PASSWORD}",
    required = true
)
private String mqttPassword;

    public static void main(String... args) {
        int exitCode = new CommandLine(new main()).execute(args);
        System.exit(exitCode);
    }

    @Override
    public Integer call() throws Exception { // your business logic goes here...
     
        System.out.println("Connecting to MQTT broker at " + mqttHost + ":" + mqttPort);
        System.out.println("MQTT user: " + mqttUser);
        System.out.println("MQTT password: " + mqttPassword);
        System.out.println("MQTT client ID: " + MqttClient.generateClientId());
        System.out.println("MQTT persistence: " + new MemoryPersistence());
        System.out.println("MQTT connect options: " + new MqttConnectOptions());
        System.out.println("MQTT connect options: " + new MqttConnectOptions());
        System.exit(3);
        MqttClient client = new MqttClient(
                "tcp://" + mqttHost + ":" + mqttPort, // URI
                MqttClient.generateClientId(), // ClientId
                new MemoryPersistence()); // Persistence

        MqttConnectOptions options = new MqttConnectOptions();
        options.setUserName(mqttUser);
        options.setPassword(mqttPassword.toCharArray());
        // Enable automatic reconnection
        options.setAutomaticReconnect(true);
        // Set keep alive interval (60 seconds)
        options.setKeepAliveInterval(60);
        // Clean session
        options.setCleanSession(true);
        
        // CountDownLatch to keep the main thread alive
        final CountDownLatch latch = new CountDownLatch(1);

        client.setCallback(new MqttCallback() {

            @Override
            public void connectionLost(Throwable cause) {
                System.err.println("Connection lost: " + (cause != null ? cause.getMessage() : "Unknown reason"));
                if (cause != null) {
                    cause.printStackTrace();
                }
                // Attempt to reconnect (automatic reconnect should handle this, but log it)
                System.out.println("Attempting to reconnect...");
            }

            @Override
            public void messageArrived(String topic, MqttMessage message) throws Exception {
                System.out.println("Message arrived on topic [" + topic + "]: " + new String(message.getPayload()));
            }

            @Override
            public void deliveryComplete(IMqttDeliveryToken token) {
                System.out.println("Delivery complete: " + token.getMessageId());
            }

        });

        // Add shutdown hook to gracefully disconnect
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("Shutting down...");
            try {
                if (client.isConnected()) {
                    client.disconnect();
                }
                client.close();
            } catch (MqttException e) {
                System.err.println("Error during shutdown: " + e.getMessage());
            }
            latch.countDown();
        }));

        try {
            System.out.println("Connecting to MQTT broker at " + mqttHost + ":" + mqttPort);
            client.connect(options);
            System.out.println("Connected successfully!");
            
            client.subscribe("#", 1);
            System.out.println("Subscribed to all topics (#)");

            // Keep the connection alive by waiting on the latch
            // This will block until shutdown hook is called
            System.out.println("Listening for messages... (Press Ctrl+C to exit)");
            latch.await();
            
        } catch (MqttException e) {
            System.err.println("MQTT Error: " + e.getMessage());
            e.printStackTrace();
            return 1;
        } finally {
            try {
                if (client.isConnected()) {
                    client.disconnect();
                }
                client.close();
            } catch (MqttException e) {
                System.err.println("Error closing client: " + e.getMessage());
            }
        }

        return 0;
    }
}