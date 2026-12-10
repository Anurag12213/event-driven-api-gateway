package in.projects.routex.management.dto.requestDto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;

@Getter
public class TenantOrganizationRequest {
    @NotBlank
    @Size(min = 1, max = 100)
    private String name;
}
