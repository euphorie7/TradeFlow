package com.euphorie.jwt_commun.dto;



import java.util.List;

public record JwtPayloadDto(
    String id,
    String email,
    String githubPseudo,
    List<String> roles
) {}