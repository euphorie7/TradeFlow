package com.euphorie.jwt_commun.records;

public record ErrorResponse(
    int status,
    String message
) {}