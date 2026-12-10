package in.projects.routex.gateway.service;

import in.projects.routex.gateway.model.CompiledRoute;
import in.projects.routex.gateway.dto.GatewayRoute;
import org.springframework.http.server.PathContainer;
import org.springframework.stereotype.Service;
import org.springframework.web.util.pattern.PathPattern;
import org.springframework.web.util.pattern.PathPatternParser;

import java.util.*;
import java.util.concurrent.atomic.AtomicReference;

@Service
public class RouteRegistry {
    private final AtomicReference<List<CompiledRoute>> routes=
            new AtomicReference<List<CompiledRoute>>(Collections.emptyList());
    private final PathPatternParser parser=new PathPatternParser();

    public void replaceAll(List<GatewayRoute> gatewayRoutes) {

        List<CompiledRoute> compiledRoutes = new ArrayList<>();
        if(gatewayRoutes!=null) {
            for(GatewayRoute route : gatewayRoutes) {
                PathPattern pattern=parser.parse(route.getPathPattern());
                compiledRoutes.add(new CompiledRoute(route,pattern,
                        sourcePrefix(route.getPathPattern())
                ));
            }
        }
        Collections.sort(compiledRoutes, new Comparator<CompiledRoute>() {
            @Override
            public int compare(CompiledRoute first, CompiledRoute second) {
                return PathPattern.SPECIFICITY_COMPARATOR.compare(
                        first.getPathPattern(),second.getPathPattern()
                );
            }
        });

        routes.set(Collections.unmodifiableList(compiledRoutes));


    }

    public Optional<CompiledRoute> find(String requestPath) {
        PathContainer path=PathContainer.parsePath(requestPath);

        for(CompiledRoute route : routes.get()) {
            if(route.getPathPattern().matches(path)){
                return Optional.of(route);
            }

        }
        return Optional.empty();
    }

    private String sourcePrefix(String pattern) {
        if(pattern.endsWith("/**")) {
            return pattern.substring(0, pattern.length() - 3);
        }
        return pattern;
    }
}
