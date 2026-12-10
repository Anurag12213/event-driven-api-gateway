package in.projects.routex.gateway.controller;

import in.projects.routex.gateway.service.GatewayService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestController
public class GatewayController {

    private final GatewayService gatewayService;
    public GatewayController(GatewayService gatewayService){
        this.gatewayService = gatewayService;
    }
    @RequestMapping("/**")
    public ResponseEntity<byte[]> proxy(HttpServletRequest request){
        return gatewayService.handle(request);
    }
}
