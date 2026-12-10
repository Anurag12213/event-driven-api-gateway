package in.projects.routex.management.repository;

import in.projects.routex.management.entity.ManagementUser;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ManagementUserRepository extends JpaRepository<ManagementUser,Long> {


    Optional<ManagementUser> findByUsername(String username);

    

    boolean existsByUsername(@NotBlank @Size(min=1, max = 100) String username);

    Optional<ManagementUser> findByOrganizationId(Long organizationId);
}
