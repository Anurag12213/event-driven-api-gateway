package in.projects.routex.management.event;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class GatewayConfigurationChnageEventService {
    private final ApplicationEventPublisher eventPublisher;

    public GatewayConfigurationChnageEventService(ApplicationEventPublisher eventPublisher) {
        this.eventPublisher = eventPublisher;
    }

    public void publish(String changeType,Long organizationId,String routeid,
                        Long configurationVersion){
        eventPublisher.publishEvent(
                new GatewayConfigurationChnageEvent(
                        UUID.randomUUID().toString(),"GATEWAY_CONFIGURATION_CHANGE",changeType,
                        organizationId,routeid,configurationVersion, LocalDateTime.now()
                )
        );

        }


}
