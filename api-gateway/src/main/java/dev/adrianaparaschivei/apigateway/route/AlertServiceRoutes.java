package dev.adrianaparaschivei.apigateway.route;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerResponse;

import static org.springframework.cloud.gateway.server.mvc.handler.GatewayRouterFunctions.route;
import static org.springframework.cloud.gateway.server.mvc.handler.HandlerFunctions.http;
import static org.springframework.cloud.gateway.server.mvc.filter.BeforeFilterFunctions.uri;
import static org.springframework.cloud.gateway.server.mvc.filter.FilterFunctions.setPath;
import static org.springframework.web.servlet.function.RequestPredicates.*;

@Configuration
public class AlertServiceRoutes {

  @Bean
  public RouterFunction<ServerResponse> alertRoutes() {
    return route("alert-service")
            // POST /alerts -> http://alert-service:8082/api/v1/alerts
            .route(POST("/alerts"), http())
            .before(uri("http://alert-service:8082"))
            .filter(setPath("/api/v1/alerts"))

            // GET /alerts -> http://alert-service:8082/api/v1/alerts
            .route(GET("/alerts"), http())
            .before(uri("http://alert-service:8082"))
            .filter(setPath("/api/v1/alerts"))

            .build()
            .and(
                route("alert-service-with-id")
                    // GET /alerts/{id} -> http://alert-service:8082/api/v1/alerts/{id}
                    .route(GET("/alerts/{id}"), http())
                    .before(uri("http://alert-service:8082"))
                    .filter(setPath("/api/v1/alerts/{id}"))

                    // PATCH /alerts/{id} -> http://alert-service:8082/api/v1/alerts/{id}
                    .route(PATCH("/alerts/{id}"), http())
                    .before(uri("http://alert-service:8082"))
                    .filter(setPath("/api/v1/alerts/{id}"))

                    // DELETE /alerts/{id} -> http://alert-service:8082/api/v1/alerts/{id}
                    .route(DELETE("/alerts/{id}"), http())
                    .before(uri("http://alert-service:8082"))
                    .filter(setPath("/api/v1/alerts/{id}"))

                    .build()
            );
  }
}
