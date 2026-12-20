package com.prj.apiroute.management.dto.requestDto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Getter
@Setter
public class RouteRequest {

    @NotBlank
    @Size(max = 100)
    private String routeId;

    @NotBlank
    @Size(max = 150)
    private String name;

    @NotBlank
    @Size(max = 500)
    private String pathPattern;

    @NotBlank
    @Size(max = 1000)
    private String targetBaseUrl;

    @NotBlank
    @Size(max = 500)
    private String targetPathPrefix;

    @NotNull(message = "requestsPerMinute is required")
    @Min(value = 1, message = "requestsPerMinute must be at least 1")
    private Integer requestsPerMinute;

    @NotNull(message = "responseTimeOutMs is required")
    @Min(value = 1, message = "responseTimeOutMs must be at least 1")
    private Integer responseTimeOutMs;


    private boolean idempotencyEnabled;
    private boolean active;

    @NotEmpty(message = "allowedMethods must not be empty")
    private Set<@NotBlank String> allowedMethods = new HashSet<>();

    @NotNull
    private List<@Valid HeaderRuleRequest> headerRules = new ArrayList<>();

}
