package com.euphorie.jwt_commun.service;




import com.euphorie.jwt_commun.dto.JwtPayloadDto;

import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;

import java.time.Instant;


import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;




public class JwtEncoderService {


    private JwtEncoder jwtEncoder;
    

    public JwtEncoderService(JwtEncoder jwtEncoder) {
        this.jwtEncoder = jwtEncoder;  
    }


    public String generateToken(JwtPayloadDto dto)
      {

        Instant now = Instant.now();

        JwtClaimsSet.Builder claims = JwtClaimsSet.builder()
            .subject(dto.id())
            .issuedAt(now)
            .expiresAt(now.plusSeconds(3600))
            .claim("roles", dto.roles());

        if (dto.email() != null) {
            claims.claim("email", dto.email());
        } else if (dto.githubPseudo() != null) {
            claims.claim("github_pseudo", dto.githubPseudo());
        }

        JwtClaimsSet payload = claims.build();

        //Je veux signer CE JWT avec HS256.
        JwsHeader header = JwsHeader
            .with(MacAlgorithm.HS256)
            .build();

        return jwtEncoder.encode(
            JwtEncoderParameters.from(header, payload)
        ).getTokenValue();
    }


    
}

