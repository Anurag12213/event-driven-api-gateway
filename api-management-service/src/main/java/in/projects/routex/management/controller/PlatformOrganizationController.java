
package in.projects.routex.management.controller;

import in.projects.routex.management.dto.requestDto.OrganizationRequest;
import in.projects.routex.management.dto.requestDto.OrganizationStatusRequest;
import in.projects.routex.management.dto.requestDto.TenantAdminRequest;
import in.projects.routex.management.dto.responseDto.OrganizationResponse;
import in.projects.routex.management.dto.responseDto.TenantAdminResponse;
import in.projects.routex.management.service.OrganizationService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/platform/organizations")
public class PlatformOrganizationController {

    private final OrganizationService organizationService;

    public PlatformOrganizationController(
            OrganizationService organizationService) {
        this.organizationService = organizationService;
    }
    //  -- CRUD -> Organizations

    // 1. Create Organization
    @PostMapping
    public ResponseEntity<OrganizationResponse> create(
            @Valid @RequestBody OrganizationRequest request) {

        OrganizationResponse organizationResponse=organizationService.create(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(organizationResponse);

    }

    // 2. Read All Organizations
    @GetMapping
    public ResponseEntity<List<OrganizationResponse>> findAll() {

        return ResponseEntity.ok(
                organizationService.findAll()
        );
    }

    // 3. Read One Organization
    @GetMapping("/{id}")
    public ResponseEntity<OrganizationResponse> findById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                organizationService.findById(id)
        );
    }

    // 4. Update Organization (PUT)
    @PutMapping("/{id}")
    public ResponseEntity<OrganizationResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody OrganizationRequest request) {

        return ResponseEntity.ok(
                organizationService.update(id, request)
        );
    }

    // 5. Partial Update (PATCH)
    @PatchMapping("/{id}/status")
    public ResponseEntity<OrganizationResponse> changeStatus(
            @PathVariable Long id,
            @Valid @RequestBody OrganizationStatusRequest request) {

        return ResponseEntity.ok(
                organizationService.changeStatus(id, request)
        );
    }

    // 6. Soft Delete Organization
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable Long id) {

        organizationService.delete(id);

        return ResponseEntity.noContent().build();
    }
    //  -- CRUD -> Tenant Admins

    //cread
    @PostMapping("/{organizationId}/tenant-admin")
    public ResponseEntity<TenantAdminResponse> createTenantAdmin(
            @PathVariable Long organizationId,
            @Valid @RequestBody TenantAdminRequest request
    ){
        return ResponseEntity.status(HttpStatus.CREATED).body(
                organizationService.createTenantAdmin(organizationId,request)
        );
    }
    //ReadOne
    //ReadAll
    @GetMapping("/{organizationId}/tenant-admin")
    public ResponseEntity<TenantAdminResponse> getTenantAdmin(@PathVariable Long organizationId){
        return ResponseEntity.ok(organizationService.getTenantAdmin(organizationId));
    }

    //update
    @PutMapping("/{organizationId}/tenant-admin")
    public ResponseEntity<TenantAdminResponse> updateTenantAdmin(@PathVariable Long organizationId,TenantAdminRequest request) {
        return ResponseEntity.ok(organizationService.updateTenantAdmin(organizationId,request));
    }
    //delete
    @DeleteMapping("/{organizationId}/tenant-admin")
    public ResponseEntity<Void>  deleteTenantAdmin(@PathVariable Long organizationId){
        organizationService.deleteTenantAdmin(organizationId);
        return ResponseEntity.noContent().build();
    }

}
