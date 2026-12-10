package in.projects.routex.management.dto.responseDto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Getter
@AllArgsConstructor
public class ErrorResponse {
    //status,message,errors,timestamp
    private int status;
    private String message;
    private Map<String, String> errors;
    private LocalDateTime timestamp;
}
