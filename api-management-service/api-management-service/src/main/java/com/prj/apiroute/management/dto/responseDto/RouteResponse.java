package com.prj.apiroute.management.dto.responseDto;

import com.prj.apiroute.management.entity.ApiRoute;
import com.prj.apiroute.management.entity.RouteHeaderRule;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Getter
@Setter
@AllArgsConstructor
public class RouteResponse {

    private String routeId;
    private Long organizationId;
    private String name;
    private String pathPattern;
    private String targetBaseUrl;
    private String targetPathPrefix;
    private Integer requestPerMinute;
    private Integer responseTimeOutMs;
    private boolean idempotencyEnabled;
    private boolean active;
    private Long configurationVersion;
    private Set<String> allowedMethod;
    private List<HeaderRuleResponse> headerRules;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static RouteResponse from(ApiRoute route){
        List<HeaderRuleResponse> rules = new ArrayList<HeaderRuleResponse>();

        for(RouteHeaderRule rule : route.getHeaderRules()){
            rules.add(HeaderRuleResponse.from(rule));
        }

        return new RouteResponse(route.getRouteId(),
                route.getOrganization().getId(),
                route.getName(),
                route.getPathPattern(),
                route.getTargetBaseUrl(),
                route.getTargetPathPrefix(),
                route.getRequestsPerMinute(),
                route.getResponseTimeoutMs(),
                route.isIdempotencyEnabled(),
                route.isActive(),
                route.getConfigurationVersion(),
                route.getAllowedMethod(),
                rules,
                route.getCreatedAt(),
                route.getUpdatedAt()
                );
    }

}
