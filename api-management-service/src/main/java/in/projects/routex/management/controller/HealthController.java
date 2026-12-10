package in.projects.routex.management.controller;

import in.projects.routex.management.dto.responseDto.HealthResponseDto;
import in.projects.routex.management.service.HealthService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/health")
public class HealthController {
    public final HealthService healthService;

    public HealthController(HealthService healthService){
        this.healthService=healthService;
    }

    @GetMapping
    public ResponseEntity<HealthResponseDto> health(){
        String dbStatus=healthService.getHealth();
        return ResponseEntity.ok(new HealthResponseDto("UP",dbStatus, LocalDateTime.now()));
    }
}
