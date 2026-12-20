package com.prj.apiroute.management.service;

import com.prj.apiroute.management.dto.requestDto.HeaderRuleRequest;
import com.prj.apiroute.management.dto.requestDto.RouteStatusRequest;
import com.prj.apiroute.management.dto.responseDto.AuditRecordResponse;
import com.prj.apiroute.management.dto.responseDto.RouteResponse;
import com.prj.apiroute.management.dto.requestDto.RouteRequest;
import com.prj.apiroute.management.dto.responseDto.RouteVersionResponse;
import com.prj.apiroute.management.entity.*;
import com.prj.apiroute.management.event.GatewayConfigurationEventService;
import com.prj.apiroute.management.exception.ApiException;
import com.prj.apiroute.management.repository.ApiRouteRepository;
import com.prj.apiroute.management.repository.AuditRecordRepository;
import com.prj.apiroute.management.repository.RouteConfigurationVersionRepository;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.net.URI;
import java.time.LocalDateTime;
import java.util.*;

@Service
@AllArgsConstructor
public class RouteService {

    private final TenantContextHolder tenantContextHolder;

    private final ApiRouteRepository apiRouteRepository;

    private final ObjectMapper objectMapper;

    private final RouteConfigurationVersionRepository routeConfigurationVersionRepository;

    private final AuditService auditService;
    private final AuditRecordRepository auditRecordRepository;

    private GatewayConfigurationEventService  gatewayConfigurationEventService;

    @Transactional
    public RouteResponse create(RouteRequest request) {
        long startedAt = System.nanoTime();

        Organization organization = tenantContextHolder.getOrganization();
        validate(request,organization);

        if(apiRouteRepository.existsByOrganizationIdAndRouteId(
                organization.getId(),request.getRouteId()
        )){
            throw new ApiException(HttpStatus.CONFLICT,"Route ID already exists for this organization");
        }

        ApiRoute route = new ApiRoute();
        route.setOrganization(organization);
        route.setConfigurationVersion(1L);
        route.setCreatedAt(LocalDateTime.now());
        apply(route,request);
        apiRouteRepository.save(route);

        saveVersion(route, "CREATED");

        auditService.record(organization,"CRAETE_ROUTE","API_ROUTE", route.getRouteId().toString(),
                startedAt,"Route configuration version 1 created");

        //event publish
        gatewayConfigurationEventService.publish("CREATED", organization.getId(), route.getRouteId(),
                route.getConfigurationVersion());

        return RouteResponse.from(route);
    }

    @Transactional(readOnly = true)
    public List<RouteResponse> findAllForTenant() {
        Organization organization = tenantContextHolder.getOrganization();
        return toResponses(apiRouteRepository.findAllByOrganizationId(organization.getId()));
    }

    @Transactional(readOnly = true)
    public RouteResponse findById(Long id) {
        Organization organization = tenantContextHolder.getOrganization();
        return RouteResponse.from(getOwnedRoute(id,organization.getId()));
    }

    @Transactional
    public RouteResponse update(Long id, RouteRequest request) {
        long startedAt = System.nanoTime();

        Organization organization = tenantContextHolder.getOrganization();
        ApiRoute route = getOwnedRoute(id, organization.getId());

        if(!route.getRouteId().equals(request.getRouteId())){
            throw new ApiException(HttpStatus.BAD_REQUEST,"routeId cannot be changed");
        }

        validate(request, organization);
        route.setConfigurationVersion(route.getConfigurationVersion()+1);
        route.setUpdatedAt(LocalDateTime.now());

        apply(route,request);

        saveVersion(route, "UPDATED");

        auditService.record(organization,"UPDATE_ROUTE","API_ROUTE", route.getRouteId().toString(),
                startedAt,"Route configuration version " +route.getConfigurationVersion() + " created");

        //event publish
        gatewayConfigurationEventService.publish("UPDATED", organization.getId(), route.getRouteId(),
                route.getConfigurationVersion());

        return RouteResponse.from(route);
    }

    @Transactional
    public RouteResponse changeStatus(Long id, RouteStatusRequest request) {
        long startedAt = System.nanoTime();

        Organization organization = tenantContextHolder.getOrganization();
        ApiRoute route = getOwnedRoute(id,organization.getId());
        route.setActive(request.getActive());
        route.setConfigurationVersion(route.getConfigurationVersion()+1);
        route.setUpdatedAt(LocalDateTime.now());

        String changeType = request.getActive() ? "ACTIVATED" : "DEACTIVATED";
        String action = request.getActive() ? "ACTIVATE_ROUTE" : "DEACTIVATE+ROUTE";

        saveVersion(route, changeType);
        auditService.record(organization,action,"API_ROUTE", route.getRouteId().toString(),
                startedAt,"Change Route Status");

        //event publish
        gatewayConfigurationEventService.publish(changeType, organization.getId(), route.getRouteId(),
                route.getConfigurationVersion());

        return RouteResponse.from(route);
    }

    @Transactional
    public void delete(Long id) {
        long startedAt = System.nanoTime();

        Organization organization = tenantContextHolder.getOrganization();
        ApiRoute route = getOwnedRoute(id, organization.getId());
        route.setConfigurationVersion(route.getConfigurationVersion()+1);
        route.setUpdatedAt(LocalDateTime.now());

        saveVersion(route, "DELETED");

        auditService.record(organization,"DELETE_ROUTE","API_ROUTE", route.getRouteId().toString(),
                startedAt,"Route configuration version"+ route.getConfigurationVersion() +"soft-deleted");

        //event publish
        gatewayConfigurationEventService.publish("DELETED", organization.getId(), route.getRouteId(),
                route.getConfigurationVersion());

        apiRouteRepository.delete(route);
    }


    private void saveVersion(ApiRoute route, String changeType) {

        RouteConfigurationVersion version = new RouteConfigurationVersion();
        version.setOrganization(route.getOrganization());
        version.setRouteId(route.getRouteId());
        version.setVersionNumber(route.getConfigurationVersion());
        version.setChangeType(changeType);
        version.setConfigurationSnapshot(objectMapper.writeValueAsString(RouteResponse.from(route)));
        version.setCreatedAt(LocalDateTime.now());
        routeConfigurationVersionRepository.save(version);
    }

    private ApiRoute getOwnedRoute(Long id, Long organizationId){
        return apiRouteRepository.findByIdAndOrganizationId(id,organizationId).orElseThrow(
                () -> new ApiException(HttpStatus.NOT_FOUND,"Route not found")
        );
    }

    private void apply(ApiRoute route, RouteRequest request){
        route.setRouteId(request.getRouteId());
        route.setName(request.getName());
        route.setPathPattern(request.getPathPattern());
        route.setTargetBaseUrl(request.getTargetBaseUrl());
        route.setTargetPathPrefix(request.getTargetPathPrefix());
        route.setRequestsPerMinute(request.getRequestsPerMinute());
        route.setResponseTimeoutMs(request.getResponseTimeOutMs());
        route.setIdempotencyEnabled(request.isIdempotencyEnabled());
        route.setActive(request.isActive());
        route.setUpdatedAt(LocalDateTime.now());
        route.setAllowedMethod(normalizeMethods(request.getAllowedMethods()));

        route.getHeaderRules().clear();
        for(HeaderRuleRequest ruleRequest : request.getHeaderRules()){
            RouteHeaderRule rule = new RouteHeaderRule();
            rule.setRoute(route);
            rule.setDirection(ruleRequest.getDirection().toUpperCase(Locale.ENGLISH));
            rule.setAction(ruleRequest.getAction().toUpperCase(Locale.ENGLISH));
            rule.setHeaderName(ruleRequest.getHeaderName());
            rule.setHeaderValue(ruleRequest.getHeaderValue());
            rule.setCreatedAt(LocalDateTime.now());
            rule.setUpdatedAt(LocalDateTime.now());
            route.getHeaderRules().add(rule);
        }
    }

    private void validate(RouteRequest request, Organization organization){
        String tenantPrefix = "/"+organization.getSlug()+"/";
        if(!request.getPathPattern().startsWith(tenantPrefix)){
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "path pattern must start with tenant prefix..");
        }

        if(!request.getTargetPathPrefix().startsWith("/")){
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "target prefix must start with /");
        }

        try {
            URI uri = URI.create(request.getTargetBaseUrl());
            if(!"http".equalsIgnoreCase(uri.getScheme()) && !"https".equalsIgnoreCase(uri.getScheme())){
                throw new IllegalArgumentException();
            }
        }catch (IllegalArgumentException exception){
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "targetBaseUrl must be a valid HTTP or HTTPS URL");
        }

        normalizeMethods(request.getAllowedMethods());

        for (HeaderRuleRequest rule : request.getHeaderRules()){
            String direction = rule.getDirection().toUpperCase(Locale.ENGLISH);
            String action = rule.getAction().toUpperCase(Locale.ENGLISH);

            if(!"REQUEST".equals(direction) && !"RESPONSE".equals(direction)){
                throw new ApiException(HttpStatus.BAD_REQUEST, "Header direction must be REQUEST or RESPONSE");
            }

            if(!"ADD".equals(action) && !"REMOVE".equals(action)){
                throw new ApiException(HttpStatus.BAD_REQUEST,"Header action must be ADD or REMOVE");
            }

            if("ADD".equals(action) &&
                    (rule.getHeaderValue() == null || rule.getHeaderValue().trim().isEmpty())){
                throw new ApiException(HttpStatus.BAD_REQUEST,"ADD header rules require headervalue");
            }
        }

    }

    private Set<String> normalizeMethods(Set<String> methods){
        Set<String> normalized = new HashSet<>();
        for(String method : methods){
            String value = method.toUpperCase(Locale.ENGLISH);
            try{
                HttpMethod.valueOf(value);
            }catch (IllegalArgumentException exception){
                throw new ApiException(HttpStatus.BAD_REQUEST,
                        "Unsupported HTTP Method"+ method);
            }
            normalized.add(value);
        }
        return normalized;
    }

    private List<RouteResponse> toResponses(List<ApiRoute> routes){
        List<RouteResponse> responses = new ArrayList<>();
        for (ApiRoute route : routes){
            responses.add(RouteResponse.from(route));
        }
        return responses;
    }
    //GATEWAY METHODS
    @Transactional(readOnly = true)
    public List<RouteResponse> findAllActiveForGateway() {
        return toResponses(apiRouteRepository.findAllByActiveTrueAndOrganizationStatus(OrganizationStatus.ACTIVE));
    }

    @Transactional(readOnly = true)
    public List<RouteVersionResponse> getVersions(String routeId) {

        Organization organization = tenantContextHolder.getOrganization();

        List<RouteVersionResponse> responses = new ArrayList<>();
        List<RouteConfigurationVersion> versions = routeConfigurationVersionRepository
                .findAllByOrganizationIdAndRouteIdOrderByVersionNumberDesc(organization.getId(),routeId);

        for (RouteConfigurationVersion version : versions){
            responses.add(RouteVersionResponse.from(version));
        }

        return responses;
    }

    @Transactional(readOnly = true)
    public List<AuditRecordResponse> getAuditRecords() {
        Organization organization = tenantContextHolder.getOrganization();

        List<AuditRecordResponse> responses = new ArrayList<AuditRecordResponse>();

        List<ControlPlaneAuditRecord> records = auditRecordRepository
                .findAllByOrganizationIdOrderByCreatedAtDesc(organization.getId());

        for(ControlPlaneAuditRecord record : records){
            responses.add(AuditRecordResponse.from(record));
        }

        return responses;
    }
}
