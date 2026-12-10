package in.projects.routex.management.controller;

import in.projects.routex.management.dto.requestDto.OrganizationRequest;
import in.projects.routex.management.dto.requestDto.TenantOrganizationRequest;
import in.projects.routex.management.dto.responseDto.OrganizationResponse;
import in.projects.routex.management.service.OrganizationService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tenant/organization")
public class TenantOrganizationController {
    private final OrganizationService organizationService;
    public TenantOrganizationController(OrganizationService organizationService) {
        this.organizationService = organizationService;
    }
    //get
    @GetMapping
    public ResponseEntity<OrganizationResponse> getOwnOrganization(){
        return ResponseEntity.ok(organizationService.getOwnOrganization());
    }
    //update->name of organization
    @PutMapping
    public ResponseEntity<OrganizationResponse> updateOwnOrganization(@Valid @RequestBody TenantOrganizationRequest request){
        return ResponseEntity.ok(organizationService.updateOwnOrganization(request));
    }

    //
}
