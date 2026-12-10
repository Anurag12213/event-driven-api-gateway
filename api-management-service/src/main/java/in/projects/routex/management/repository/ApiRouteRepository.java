package in.projects.routex.management.repository;

import in.projects.routex.management.entity.ApiRoute;

import in.projects.routex.management.entity.OrganizationStatus;
import org.springframework.data.jpa.repository.JpaRepository;


import java.util.List;
import java.util.Optional;

public interface ApiRouteRepository extends JpaRepository<ApiRoute,Long> {
    Boolean existsByOrganizationIdAndRouteId(Long id, String routeId);

    List<ApiRoute> findAllByOrganizationId(Long id);

    Optional<ApiRoute> findByIdAndOrganizationId(Long id, Long orgId);

    List<ApiRoute> findAllByActiveTrueAndOrganizationStatus(OrganizationStatus organizationStatus);
}
