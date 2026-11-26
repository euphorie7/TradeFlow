package com.euphorie.jwt_commun.config;

import org.springframework.context.annotation.Bean;import java.nio.charset.StandardCharsets;
// security
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;



public class JwtEncoderConfig {
    

    @Bean 
    public JwtEncoder jwtEncoder(@Value("${jwt.secret:}") String jwtSecret) {

        if(jwtSecret == null || jwtSecret.isBlank()) {
            throw new IllegalStateException("JWT secret is missing");
        }
        
          System.out.println("JWT secret length: " + jwtSecret.length());
    System.out.println("JWT secret hash: " + jwtSecret.hashCode());

        SecretKey key = new SecretKeySpec(
            jwtSecret.getBytes(StandardCharsets.UTF_8),
            "HmacSHA256" // etiquette
        );

        return NimbusJwtEncoder
            .withSecretKey(key)
            .algorithm(MacAlgorithm.HS256)
            .build();
    }
}