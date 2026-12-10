package in.projects.routex.management.exception;

import in.projects.routex.management.dto.responseDto.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;

import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler
    public ResponseEntity<ErrorResponse> handleApiException(ApiException exception) {
        return response(exception.getStatus(),exception.getMessage(),null);
    }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleMethodArgumentNotValidException(MethodArgumentNotValidException exception) {
        Map<String, String> errors = new LinkedHashMap<>();
        exception.getBindingResult().getFieldErrors().forEach(
                (fieldError) -> {
                    errors.put(fieldError.getField(), fieldError.getDefaultMessage());
                }
        );
        return response(HttpStatus.BAD_REQUEST,"Request Validation Failed",errors);
    }
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleApiException(Exception exception) {
        exception.printStackTrace();
        return  response(HttpStatus.INTERNAL_SERVER_ERROR,"Unexpected Server Error",null);
    }

    private ResponseEntity<ErrorResponse> response(HttpStatus status, String message, Map<String, String> errors) {
        ErrorResponse body=new ErrorResponse(status.value(),message,errors, LocalDateTime.now());
        return ResponseEntity.status(status).body(body);
    }
}
