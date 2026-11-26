package com.euphorie.apiGateway.security.exception;

public record ErrorResponse(
    int status,
    String message
) {}