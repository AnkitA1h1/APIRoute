package com.prj.apiroute.gateway.service;

import com.prj.apiroute.gateway.client.ManagementApiClient;
import com.prj.apiroute.gateway.dto.GatewayRoute;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class GatewayConfigurationLoader implements ApplicationRunner {

    private final ManagementApiClient managementApiClient;

    public GatewayConfigurationLoader(ManagementApiClient managementApiClient) {
        this.managementApiClient = managementApiClient;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        refreshRoutes();
    }

    public void refreshRoutes() {
        List<GatewayRoute> routes = managementApiClient.fetchActiveRoutes();

        for (GatewayRoute route : routes) {
            System.out.println("Route : " + route.getTargetPathPrefix());
        }
    }
}
