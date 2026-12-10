package in.projects.routex.management.dto.responseDto;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
public class HealthResponseDto {

    private String serviceStatus;
    private String dbStatus;
    private LocalDateTime timeStamp;
}
