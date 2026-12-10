package in.projects.routex.management.service;

import in.projects.routex.management.entity.Organization;
import in.projects.routex.management.entity.OrganizationStatus;
import in.projects.routex.management.exception.ApiException;
import in.projects.routex.management.repository.OrganizationRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

@Component
public class TenantContext {
    private OrganizationRepository organizationRepository;
    public TenantContext(OrganizationRepository organizationRepository) {
        this.organizationRepository = organizationRepository;
    }

    public Organization getOrganization() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if(!(authentication instanceof JwtAuthenticationToken)){
            throw new ApiException(HttpStatus.FORBIDDEN,"Tenant identity is missing");
        }
        Long organizationId =((JwtAuthenticationToken)authentication).getToken().getClaim("organizationId");
        if(organizationId == null){
            throw new ApiException(HttpStatus.FORBIDDEN,"Tenant identity is missing");
        }
        Organization organization = organizationRepository.findById(organizationId).orElseThrow(
                () -> new ApiException(HttpStatus.FORBIDDEN,"This Organization is not active")
        );
        if(!(OrganizationStatus.ACTIVE.equals(organization.getStatus()))){
            throw new ApiException(HttpStatus.FORBIDDEN,"This Organization is not active");
        }
        return organization;

    }
}
