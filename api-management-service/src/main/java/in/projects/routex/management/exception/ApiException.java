package in.projects.routex.management.exception;

import com.sun.net.httpserver.HttpsServer;
import org.springframework.http.HttpStatus;

public class ApiException extends
RuntimeException{
    private final HttpStatus status;
    public ApiException(HttpStatus status,String message){
        super(message);
        this.status=status;
    }

    public HttpStatus getStatus(){
        return status;
    }
}
