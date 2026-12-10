package in.projects.routex.gateway.event;

import in.projects.routex.gateway.service.GatewayConfigurationLoader;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class ConfigurationEventConsumer {
    private final GatewayConfigurationLoader gatewayConfigurationLoader;

    public ConfigurationEventConsumer(GatewayConfigurationLoader gatewayConfigurationLoader) {
        this.gatewayConfigurationLoader = gatewayConfigurationLoader;
    }
    @KafkaListener(topics = "${gateway.kafka.configuration-topic}",
    groupId = "${gateway.kafka.configuration-group}")
    public void configurationChanged(String event) {
        System.out.println("Gateway configuration notification recieved:"+event);

        gatewayConfigurationLoader.refresh();

        System.out.println("Gateway configuration updated:"+event);
    }
}
