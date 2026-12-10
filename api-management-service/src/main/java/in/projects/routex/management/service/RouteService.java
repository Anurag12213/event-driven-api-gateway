package in.projects.routex.management.service;

import in.projects.routex.management.dto.requestDto.HeaderRuleRequest;
import in.projects.routex.management.dto.requestDto.RouteRequest;
import in.projects.routex.management.dto.requestDto.RouteStatusRequest;
import in.projects.routex.management.dto.responseDto.AuditRecordResponse;
import in.projects.routex.management.dto.responseDto.RouteResponse;
import in.projects.routex.management.dto.responseDto.RouteVersionResponse;
import in.projects.routex.management.entity.*;
import in.projects.routex.management.event.GatewayConfigurationChnageEventService;
import in.projects.routex.management.exception.ApiException;
import in.projects.routex.management.repository.ApiRouteRepository;

import in.projects.routex.management.repository.ControlPlaneAuditRecordRepository;
import in.projects.routex.management.repository.RouteConfigurationVersionRepository;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.RouteMatcher;
import tools.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.URISyntaxException;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class RouteService {
    private final ApiRouteRepository apiRouteRepository;
    private final TenantContext tenantContext;
    private final ObjectMapper objectMapper;
    private final RouteConfigurationVersionRepository versionRepository;
    private final AuditService auditService;
    private final ControlPlaneAuditRecordRepository auditRepository;
    private final GatewayConfigurationChnageEventService eventService;

    public RouteService(ApiRouteRepository apiRouteRepository, TenantContext tenantContext, ObjectMapper objectMapper, RouteConfigurationVersionRepository routeConfigurationVersionRepository, RouteConfigurationVersionRepository versionRepository, AuditService auditService, ControlPlaneAuditRecordRepository auditRepository, GatewayConfigurationChnageEventService eventService) {
        this.apiRouteRepository = apiRouteRepository;
        this.tenantContext = tenantContext;
        this.objectMapper = objectMapper;
        this.versionRepository = versionRepository;
        this.auditService = auditService;
        this.auditRepository = auditRepository;
        this.eventService = eventService;
    }

    @Transactional
    public RouteResponse create(RouteRequest request){
        long startedAt=System.nanoTime();
        Organization organization = tenantContext.getOrganization();
        validate(request,organization);
        if(apiRouteRepository.existsByOrganizationIdAndRouteId(organization.getId(),request.getRouteId())){
            throw new ApiException(HttpStatus.BAD_REQUEST,"Route ID is already exists for this organization");
        }
        ApiRoute route = new ApiRoute();
        route.setOrganization(organization);
        route.setConfigurationVersion(1L);
        route.setCreatedAt(LocalDateTime.now());
        apply(route,request);
        apiRouteRepository.save(route);
        saveVersion(route,"CREATED");
        auditService.record(organization,"CREATE_ROUTE","API_ROUTE",
                route.getId().toString(),startedAt,
                "Route configuration version 1 created");

        eventService.publish("CREATED",organization.getId(),
                route.getRouteId(),route.getConfigurationVersion());
        return RouteResponse.from(route);
    }

    @Transactional
    public List<RouteResponse> findAllForTenant(){
        Organization organization = tenantContext.getOrganization();
        return toResponses(apiRouteRepository.findAllByOrganizationId(organization.getId()));
    }

    @Transactional
    public RouteResponse findById(Long id){
        Long startedAt=System.nanoTime();

        Organization organization = tenantContext.getOrganization();
        ApiRoute route = getOwnRoute(id,organization.getId());
        return RouteResponse.from(route);
    }
    @Transactional
    public RouteResponse update(Long id,RouteRequest request){
        Long startedAt=System.nanoTime();
        Organization organization = tenantContext.getOrganization();
        ApiRoute route=getOwnRoute(id,organization.getId());
        if(!route.getRouteId().equals(request.getRouteId())){
            throw new ApiException(HttpStatus.BAD_REQUEST,"Route ID does not match");
        }
        validate(request,organization);
        route.setConfigurationVersion(route.getConfigurationVersion()+1);
        apply(route,request);
        saveVersion(route,"UPDATED");
        //audits
        auditService.record(organization,"UPDATE_ROUTE","API_ROUTE",
                route.getId().toString(),startedAt,
                "Route configuration version "+route.getConfigurationVersion()+"created");
        //trigger event
        eventService.publish("UPDATED",organization.getId(),
                route.getRouteId(),route.getConfigurationVersion());
        return RouteResponse.from(route);
    }
    @Transactional
    public RouteResponse changeStatus(Long id, RouteStatusRequest request ){
        Long startedAt=System.nanoTime();
        Organization organization = tenantContext.getOrganization();
        ApiRoute route = getOwnRoute(id,organization.getId());
        route.setActive(request.getActive());
        route.setConfigurationVersion(route.getConfigurationVersion()+1);
        route.setUpdatedAt(LocalDateTime.now());
        String changeType=request.getActive()?"ACTIVATED":"DEACTIVATED";
        saveVersion(route,changeType);
        auditService.record(organization,"UPDATE_ROUTE_STATUS","API_ROUTE",
                route.getId().toString(),startedAt,
                "Route Status change to"+changeType);
        //trigger event
        eventService.publish(changeType,organization.getId(),
                route.getRouteId(),route.getConfigurationVersion());
        return RouteResponse.from(route);
    }
    @Transactional
    public void delete(Long id){
        Long startedAt=System.nanoTime();
        Organization organization = tenantContext.getOrganization();
        ApiRoute route = getOwnRoute(id,organization.getId());
        route.setConfigurationVersion(route.getConfigurationVersion()+1);
        route.setUpdatedAt(LocalDateTime.now());
        saveVersion(route,"DELETED");
        auditService.record(organization,"DELETED_ROUTE","API_ROUTE",
                route.getId().toString(),startedAt,
                "Route DELETED");
        //trigger event
        eventService.publish("DELETED",organization.getId(),
                route.getRouteId(),route.getConfigurationVersion());
        apiRouteRepository.delete(route);

    }

    private ApiRoute getOwnRoute(Long id,Long orgId){
        return apiRouteRepository.findByIdAndOrganizationId(id,orgId).orElseThrow(
                ()-> new ApiException(HttpStatus.NOT_FOUND,"Route not found ")
        );
    }

    private List<RouteResponse> toResponses(List<ApiRoute> routes) {
        List<RouteResponse> responses = new ArrayList<>();
        for(ApiRoute route : routes){
            RouteResponse routeResponse = RouteResponse.from(route);
            responses.add(routeResponse);
        }
        return responses;
    }



    private void validate(RouteRequest request,Organization organization){
        String tenantPrefix="/"+organization.getSlug()+"/";
        if(!request.getPathPattern().startsWith(tenantPrefix)){
            throw new ApiException(HttpStatus.BAD_REQUEST,"pathPattern must starts with the tenant prefix"+tenantPrefix);
        }
        if(!request.getTargetPathPrefix().startsWith("/")){
            throw new ApiException(HttpStatus.BAD_REQUEST,"targetPathPrefix must starts with /");
        }

        try{
            URI uri = new URI(request.getTargetBaseUrl());
            if(!"http".equalsIgnoreCase(uri.getScheme()) && 
                    !"https".equalsIgnoreCase(uri.getScheme())){
                throw new IllegalArgumentException();
            }
        }
        catch (IllegalArgumentException | URISyntaxException exception  ){
            throw  new ApiException(HttpStatus.BAD_REQUEST,"targetBaseUrl must be a valid HTTTP or HTTPS URL");
        }
        normalizeMethods(request.getAllowedMethod());

        for (HeaderRuleRequest rule:request.getHeaderRules()) {
            String direction=rule.getDirection().toUpperCase(Locale.ENGLISH);
            String action=rule.getAction().toUpperCase(Locale.ENGLISH);

            if(!"REQUEST".equalsIgnoreCase(direction) && !"RESPONSE".equalsIgnoreCase(direction)){
                throw new ApiException(HttpStatus.BAD_REQUEST,"action must be either REQUEST or RESPONSE");
            }
            if(!"ADD".equals(action) && !"REMOVE".equals(action)){
                throw new ApiException(HttpStatus.BAD_REQUEST,"action must be either ADD or REMOVE");
            }
            if("ADD".equals(action) && (rule.getHeaderValue()==null || rule.getHeaderValue().trim().isEmpty())){
                throw new ApiException(HttpStatus.BAD_REQUEST,"ADD header rule require headervalue");
            }
        }

    }

    private Set<String> normalizeMethods(Set< String> methods) {
        Set<String> normalized=new HashSet<>();
        for(String method:methods){
            String value=method.toUpperCase(Locale.ENGLISH);
            try{
                HttpMethod.valueOf(value);
            }
            catch (IllegalArgumentException exception){
                throw  new ApiException(HttpStatus.BAD_REQUEST,"Unsupported HTTP method "+method);
            }
            normalized.add(value);
        }
        return normalized;

    }
    private void apply(ApiRoute route,RouteRequest request){
        route.setRouteId(request.getRouteId());
        route.setName(request.getName());
        route.setPathPattern(request.getPathPattern());
        route.setTargetBaseUrl(request.getTargetBaseUrl());
        route.setTargetPathPrefix(request.getTargetPathPrefix());
        route.setRequestPerMinute(request.getRequestPerMinute());
        route.setResponseTimeoutsMs(request.getResponseTimeoutsMs());
        route.setIdempotencyEnabled(request.isIdempotencyEnabled());
        route.setActive(request.isActive());
        route.setUpdatedAt(LocalDateTime.now());
        route.setAllowedMethod(normalizeMethods(request.getAllowedMethod()));
        route.getHeaderRules().clear();
        for(HeaderRuleRequest ruleRequest:request.getHeaderRules()){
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
    @Transactional(readOnly = true)
    public List<RouteResponse> findAllActiveForGateway() {
        return toResponses(
                apiRouteRepository.findAllByActiveTrueAndOrganizationStatus(OrganizationStatus.ACTIVE)
        );
    }

    private void saveVersion(ApiRoute route,String changeType){
        RouteConfigurationVersion version = new RouteConfigurationVersion();
        version.setOrganization(route.getOrganization());
        version.setRouteId(route.getRouteId());
        version.setVersionNumber(route.getConfigurationVersion());
        version.setChangeType(changeType);
        version.setConfigurationSnapshot(objectMapper.writeValueAsString(RouteResponse.from(route)));
        version.setCreatedAt(LocalDateTime.now());
        versionRepository.save(version);

    }
    //Gateway Methods
    @Transactional(readOnly = true)
    public List<RouteVersionResponse> getVersions(String routeId) {
        Organization organization=tenantContext.getOrganization();
        List<RouteVersionResponse> response=new ArrayList<>();

        List<RouteConfigurationVersion> versions=versionRepository.findAllByOrganizationIdAndRouteIdOrderByVersionNumberDesc(organization.getId(),routeId);
        for (RouteConfigurationVersion version:versions){
            response.add(RouteVersionResponse.from(version));
        }
        return response;
    }
    @Transactional(readOnly = true)
    public List<AuditRecordResponse> getAuditRecords() {
        Organization organization=tenantContext.getOrganization();
        List<AuditRecordResponse> response=new ArrayList<>();
        List<ControlPlaneAuditRecord> records=auditRepository.findAllByOrganizationIdOrderByCreatedAtDesc(organization.getId());

        for(ControlPlaneAuditRecord record:records){
            response.add(AuditRecordResponse.from(record));
        }
        return response;
    }
}
