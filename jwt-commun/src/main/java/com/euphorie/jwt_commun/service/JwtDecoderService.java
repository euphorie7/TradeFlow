package com.euphorie.jwt_commun.service;


import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.Jwt;


public class JwtDecoderService {

    private JwtDecoder jwtDecoder;

    public JwtDecoderService(JwtDecoder jwtDecoder) {
        this.jwtDecoder = jwtDecoder;
    }

    public Jwt valider(String token) {

          return jwtDecoder.decode(token);
        
    }
}
