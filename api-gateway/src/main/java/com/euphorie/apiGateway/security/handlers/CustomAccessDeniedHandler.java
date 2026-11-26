package com.euphorie.apiGateway.security.handlers;

import org.springframework.security.web.server.authorization.ServerAccessDeniedHandler;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import com.euphorie.apiGateway.security.exception.ErrorResponse;
import tools.jackson.databind.ObjectMapper;
import org.springframework.http.server.reactive.ServerHttpResponse;

import reactor.core.publisher.Mono;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
@Component
public class CustomAccessDeniedHandler
        implements ServerAccessDeniedHandler  {

    private final ObjectMapper objectMapper;

    public CustomAccessDeniedHandler(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public  Mono<Void> handle(
        ServerWebExchange exchange,
        AccessDeniedException exception
    ) {

        ServerHttpResponse response = exchange.getResponse();

        response.setStatusCode(HttpStatus.FORBIDDEN);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);

        try {
            byte[] body = objectMapper.writeValueAsBytes(
                new ErrorResponse(403, "Access denied")
            );

            return response.writeWith(
                Mono.just(response.bufferFactory().wrap(body))
            );

        } catch (Exception e) {
            return Mono.error(e);
        }
    }
}