package dev.adrianaparaschivei.apigateway.route;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerResponse;

import static org.springframework.cloud.gateway.server.mvc.handler.GatewayRouterFunctions.route;
import static org.springframework.cloud.gateway.server.mvc.handler.HandlerFunctions.http;
import static org.springframework.cloud.gateway.server.mvc.filter.BeforeFilterFunctions.uri;
import static org.springframework.cloud.gateway.server.mvc.filter.FilterFunctions.setPath;
import static org.springframework.web.servlet.function.RequestPredicates.POST;

@Configuration
public class AuthServiceRoutes {

  @Bean
  public RouterFunction<ServerResponse> authRoutes() {
    return route("auth-service")
            // POST /register -> http://auth-service:8081/api/v1/auth/register
            .route(POST("/register"), http())
            .before(uri("http://auth-service:8081"))
            .filter(setPath("/api/v1/auth/register"))

            // POST /login -> http://auth-service:8081/api/v1/auth/login
            .route(POST("/login"), http())
            .before(uri("http://auth-service:8081"))
            .filter(setPath("/api/v1/auth/login"))

            .build();
  }
}
