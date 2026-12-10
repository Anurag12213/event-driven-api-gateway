package in.projects.routex.management.dto.requestDto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;

@Getter
public class TenantAdminRequest {
    @NotBlank
    @Size(min=1, max = 100)
    private String username;
    @NotBlank
    @Size(min = 8, max = 100)
    private String password;

    private boolean enaabled= true;

}
