package com.euphorie.jwt_commun;


import org.springframework.security.web.server.ServerAuthenticationEntryPoint;
import org.springframework.security.core.AuthenticationException;


import tools.jackson.databind.ObjectMapper;
import org.springframework.http.server.reactive.ServerHttpResponse;

import reactor.core.publisher.Mono;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;

import org.springframework.web.server.ServerWebExchange;

import com.euphorie.jwt_commun.records.ErrorResponse;

public class ReactiveAuthenticationEntryPoint
        implements ServerAuthenticationEntryPoint {

    private final ObjectMapper objectMapper;

    public ReactiveAuthenticationEntryPoint(ObjectMapper objectMapper) {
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