package in.projects.routex.management.dto.responseDto;

import in.projects.routex.management.entity.ControlPlaneAuditRecord;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class AuditRecordResponse {
    private Long id;
    private String actor;
    private String action;
    private String resourceType;
    private String resourceId;
    private String correlationId;
    private Long duraationMs;
    private String result;
    private String details;
    private LocalDateTime createdAt;

    public static AuditRecordResponse from(ControlPlaneAuditRecord record){
        return new AuditRecordResponse(
                record.getId(),
                record.getActor(),
                record.getAction(),
                record.getResourceType(),
                record.getResourceId(),
                record.getCorrelationId(),
                record.getDurationMs(),
                record.getResult(),
                record.getDetails(),
                record.getCreatedAt()
        );
    }

}
