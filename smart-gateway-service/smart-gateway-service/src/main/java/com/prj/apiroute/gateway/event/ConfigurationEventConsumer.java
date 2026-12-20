package com.prj.apiroute.gateway.event;

import com.prj.apiroute.gateway.service.GatewayConfigurationLoader;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class ConfigurationEventConsumer {

    private final GatewayConfigurationLoader gatewayConfigurationLoader;
    public ConfigurationEventConsumer(GatewayConfigurationLoader gatewayConfigurationLoader) {
        this.gatewayConfigurationLoader = gatewayConfigurationLoader;
    }

    @KafkaListener(topics = "${gateway.kafka.configuration-topic}", groupId = "${gateway.kafka.configuration-group}")
    public void configurationChanged(String event) {
        System.out.println("Gateway configuration changed: " + event);

        gatewayConfigurationLoader.refreshRoutes();

        System.out.println("Gateway configuration updated: " + event);
    }
}
