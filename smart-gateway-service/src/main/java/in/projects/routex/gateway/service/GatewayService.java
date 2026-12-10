package in.projects.routex.gateway.service;

import in.projects.routex.gateway.client.ManagementApiClient;
import in.projects.routex.gateway.model.CompiledRoute;
import in.projects.routex.gateway.dto.GatewayRoute;
import in.projects.routex.gateway.dto.responseDto.GatewayErrorResponse;
import in.projects.routex.gateway.model.RateLimitResult;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
public class GatewayService {
    private final RouteRegistry routeRegistry;
    private final ObjectMapper objectMapper;
    private final RateLimitService rateLimitService;
    public GatewayService(ManagementApiClient managementApiClient, RouteRegistry routeRegistry, RouteRegistry routeRegistry1, ObjectMapper objectMapper, RateLimitService ateLimitService) {
        this.routeRegistry = routeRegistry1;
        this.objectMapper = objectMapper;
        this.rateLimitService = rateLimitService;
    }
    public ResponseEntity<byte[]> handle(HttpServletRequest request) {
        long startedAt=System.nanoTime();
        String correlationId= correlationId(request);
        Optional<CompiledRoute> matchedRoute=routeRegistry.find(request.getRequestURI());

        String outcome="TARGET_ERROR";
        int statusCode=HttpStatus.INTERNAL_SERVER_ERROR.value();
        boolean rateLimited=false;
        HttpHeaders policyHeaders=new HttpHeaders();

        if(!matchedRoute.isPresent()) {
            outcome="ROUTE_NOT_FOUND";
            statusCode= HttpStatus.NOT_FOUND.value();

            return error(HttpStatus.NOT_FOUND,"No active route matches",
                    correlationId,null);
        }

        CompiledRoute compiledRoute=matchedRoute.get();
        GatewayRoute  route=compiledRoute.getGatewayRoute();

        if(!route.getAllowedMethods().contains(request.getMethod())) {
            outcome="METHOD_NOT_ALLOWED";
            statusCode=HttpStatus.METHOD_NOT_ALLOWED.value();

            HttpHeaders headers=new HttpHeaders();
            headers.set(HttpHeaders.ALLOW,String.join(", ",route.getAllowedMethods()));
            return error(HttpStatus.METHOD_NOT_ALLOWED,"METHOD_NOT_ALLOWED",correlationId,headers);
        }
        //2. Find Rate Limiting Rules and Apply it
        RateLimitResult rateLimit=rateLimitService.check(route,request.getRemoteAddr());
        policyHeaders=rateLimitHeader(rateLimit);
        if(!rateLimit.isAlllowed()){
            rateLimited=true;
            outcome="RATE_LIMITED";
            statusCode=HttpStatus.TOO_MANY_REQUESTS.value();
            policyHeaders.set(HttpHeaders.RETRY_AFTER,String.valueOf(rateLimit.getRetryAfterSeconds()));
            return error(HttpStatus.TOO_MANY_REQUESTS,"Rate Limit Exceed",
                    correlationId,policyHeaders);
        }
        //3. Idempotency Check
        if(route.isIdempotencyEnabled() && request.getMethod().equals("POST")){

        }
        //4. Header Rules to Request

        //5. Redirect our end user to target

        //6 Header Rules to Response

        //7. Store response if idempotency enabled

        //8. Return Result to client
    }

    private String correlationId(HttpServletRequest request) {

        String correlationId = request.getHeader("X-Correlation-ID");

        if (correlationId == null || correlationId.trim().isEmpty()) {
            return UUID.randomUUID().toString();
        }

        return correlationId;
    }
    private ResponseEntity<byte[]> error(HttpStatus status, String message, String correlationId, HttpHeaders additionalHeaders) {
        GatewayErrorResponse response=new GatewayErrorResponse(status.value(),message,correlationId, LocalDateTime.now());

        HttpHeaders headers=additionalHeaders==null?new HttpHeaders():additionalHeaders;

        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("X-Correlation-ID", correlationId);

        return ResponseEntity.status(status).headers(headers).body(objectMapper.writeValueAsString(response).getBytes(StandardCharsets.UTF_8));
    }
    private HttpHeaders rateLimitHeader(RateLimitResult result) {
        HttpHeaders headers=new HttpHeaders();
        if(result.getLimit()>0){
            headers.set("X-RateLimit-Limit",String.valueOf(result.getLimit()));
            headers.set("X-RateLimit-Remaining",String.valueOf(result.getRemaining()));
        }
        return headers;

    }
}
