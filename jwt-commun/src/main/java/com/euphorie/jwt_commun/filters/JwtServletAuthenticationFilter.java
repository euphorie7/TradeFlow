package com.euphorie.jwt_commun.filters;

import java.io.IOException;
import java.util.ArrayList;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.filter.OncePerRequestFilter;

import com.euphorie.jwt_commun.service.JwtDecoderService;

public class JwtServletAuthenticationFilter extends OncePerRequestFilter {

    private final JwtDecoderService jwtDecoderService;

    public JwtServletAuthenticationFilter(JwtDecoderService jwtDecoderService) {
        this.jwtDecoderService = jwtDecoderService;
    }

    @Override
    protected void doFilterInternal(
        HttpServletRequest request,
        HttpServletResponse response,
        FilterChain filterChain
    ) throws ServletException, IOException {

        String token = null;

        // Récupération depuis le header Authorization
        String authorization = request.getHeader("Authorization");

        if (authorization != null && authorization.startsWith("Bearer ")) {
            token = authorization.substring(7);
        }

        // Récupération depuis les cookies
        if (token == null && request.getCookies() != null) {
            for (Cookie cookie : request.getCookies()) {
                if ("access_token".equals(cookie.getName())) {
                    token = cookie.getValue();
                    break;
                }
            }
        }

        if (token == null) {
            filterChain.doFilter(request, response);
            return;
        }

        // Validation du JWT
        Jwt payload;

        try {
            payload = jwtDecoderService.valider(token);
        } catch (JwtException e) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        // Création de l'objet Authentication
        Authentication authentication = new JwtAuthenticationToken(
            payload,
            new ArrayList<GrantedAuthority>()
        );

        // Alimentation du SecurityContext
        SecurityContextHolder.getContext()
            .setAuthentication(authentication);

        filterChain.doFilter(request, response);
    }
}