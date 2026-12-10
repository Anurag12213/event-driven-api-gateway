package in.projects.routex.management.controller;

import in.projects.routex.management.dto.requestDto.RouteRequest;
import in.projects.routex.management.dto.requestDto.RouteStatusRequest;
import in.projects.routex.management.dto.responseDto.AuditRecordResponse;
import in.projects.routex.management.dto.responseDto.RouteResponse;
import in.projects.routex.management.dto.responseDto.RouteVersionResponse;
import in.projects.routex.management.service.RouteService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tenant/")
public class TenantRouteController {
    public final RouteService routeService;
    public TenantRouteController(RouteService routeService) {
        this.routeService = routeService;
    }

//    CRUD-> On Routes
    //1. Create\
    @PostMapping("/routes")
    public ResponseEntity<RouteResponse> create(@Valid @RequestBody RouteRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(routeService.create(request));
    }
    //2. Get,getAll
    @GetMapping("/routes/{id}")
    public ResponseEntity<RouteResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(routeService.findById(id));
    }
    @GetMapping("/routes")
    public ResponseEntity<List<RouteResponse>> findAll() {
        return ResponseEntity.ok(routeService.findAllForTenant());
    }
    //3. update
    @PutMapping("/routes/{id}")
    public ResponseEntity<RouteResponse> update(@PathVariable Long id, @Valid @RequestBody RouteRequest request) {
        return  ResponseEntity.ok(routeService.update(id,request));

    }
    //4. Patch request
    @PatchMapping("/routes/{id}/status")
    public ResponseEntity<RouteResponse> changeStatus(@PathVariable Long id, @Valid @RequestBody RouteStatusRequest request) {
        return ResponseEntity.ok(routeService.changeStatus(id,request));
    }
    //5. delete Patch request
    @DeleteMapping("/routes/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        routeService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/route-versions/{routeId}")
    public ResponseEntity<List<RouteVersionResponse>> findByRouteId(@PathVariable String routeId) {
        return ResponseEntity.ok(routeService.getVersions(routeId));
    }

    //audit records get by tenent
    @GetMapping("/audit-records")
    public ResponseEntity<List<AuditRecordResponse>> getAuditRecords(){
        return ResponseEntity.ok(routeService.getAuditRecords());
    }

}
