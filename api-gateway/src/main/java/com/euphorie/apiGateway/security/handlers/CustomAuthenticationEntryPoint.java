package com.euphorie.apiGateway.security.handlers;

import org.springframework.security.web.server.ServerAuthenticationEntryPoint;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Component;

import com.euphorie.apiGateway.security.exception.ErrorResponse;
import tools.jackson.databind.ObjectMapper;
import org.springframework.http.server.reactive.ServerHttpResponse;

import reactor.core.publisher.Mono;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;

import org.springframework.web.server.ServerWebExchange;
@Component
public class CustomAuthenticationEntryPoint
        implements ServerAuthenticationEntryPoint {

    private final ObjectMapper objectMapper;

    public CustomAuthenticationEntryPoint(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public Mono<Void> commence(
        ServerWebExchange exchange,
        AuthenticationException exception
    ) {

        ServerHttpResponse response = exchange.getResponse();

        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);

        try {
            byte[] body = objectMapper.writeValueAsBytes(
                new ErrorResponse(401, "Unauthorized")
            );

            return response.writeWith(
                Mono.just(response.bufferFactory().wrap(body))
            );

        } catch (Exception e) {
            return Mono.error(e);
        }
    }
}