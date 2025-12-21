package dev.adrianaparaschivei.apigateway.route;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerResponse;

import static org.springframework.cloud.gateway.server.mvc.filter.FilterFunctions.rewritePath;
import static org.springframework.cloud.gateway.server.mvc.handler.GatewayRouterFunctions.route;
import static org.springframework.cloud.gateway.server.mvc.handler.HandlerFunctions.http;
import static org.springframework.web.servlet.function.RequestPredicates.GET;

@Configuration
public class RateServiceRoutes {

    @Bean
    public RouterFunction<ServerResponse> rateRoutes() {
        return route("rate-service")
                // Catch-all for /assets, /assets/{id}, /assets/search
                // Rewrite: /assets/XYZ -> /api/v1/assets/XYZ
                .route(GET("/assets/**"), http("http://rate-service:8083"))
                .filter(rewritePath("/assets(?<segment>/?.*)", "/api/v1/assets${segment}"))
                .build();
    }
}
