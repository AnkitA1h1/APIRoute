package com.prj.apiroute.management.event;

import lombok.AllArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@AllArgsConstructor
public class GatewayConfigurationEventService {

    private final ApplicationEventPublisher publisher;
    //local event publish
    public void publish(String changeType, Long organizationId, String routeId, Long configurationVersion){

        publisher.publishEvent(new GatewayConfigurationChangeEvent(UUID.randomUUID().toString(),
                "GATEWAY_CONFIGURATION_CHANGED",changeType,organizationId,routeId,configurationVersion, LocalDateTime.now()));
    }
}
