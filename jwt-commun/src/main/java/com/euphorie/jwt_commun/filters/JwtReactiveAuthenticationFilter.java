package com.euphorie.jwt_commun.filters;

import java.util.ArrayList;

import com.euphorie.jwt_commun.service.JwtDecoderService;

import org.springframework.http.HttpCookie;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;

import reactor.core.publisher.Mono;

public class JwtReactiveAuthenticationFilter implements WebFilter{

        private final JwtDecoderService jwtDecoderService;

        public JwtReactiveAuthenticationFilter(JwtDecoderService jwtDecoderService) {
            this.jwtDecoderService = jwtDecoderService;
        }

        @Override
        public Mono<Void> filter(
            ServerWebExchange exchange,
            WebFilterChain filterChain
        ) {

                ServerHttpRequest  request = exchange.getRequest();
                ServerHttpResponse response = exchange.getResponse();

                    String token = null;

                    // focus sur l'objet authorization
                    String authorization = request.getHeaders().getFirst("Authorization");

                    // si y a pas un bearer token on n'eglige et passe au method security ! 

                    if (authorization != null && authorization.startsWith("Bearer ")) {
                        token = authorization.substring(7);
                    }

                    if (token == null) {
                        HttpCookie cookie =
                            request.getCookies().getFirst("access_token");

                        if (cookie != null) {
                            token = cookie.getValue();
                        }
                    }

                    if (token == null) {
                        return filterChain.filter(exchange);
                    }

                    // decode rle token

                    Jwt payload  =  jwtDecoderService.valider(token);
                    
                    // creer l'objet authentification a mettre dans security context  pour que cet objet rentre en interaction avec beans de spring 
                    // (un cnstructeur parmis les autres qui permet de  imti authenticated a true)
                    Authentication authentication =    new JwtAuthenticationToken(  payload,
                                                                                    new ArrayList<GrantedAuthority>());

                    System.out.println("authenticated = " + authentication.isAuthenticated());
                    System.out.println("authorities = " + authentication.getAuthorities());


                    return filterChain.filter(exchange)
                            .contextWrite(
                                ReactiveSecurityContextHolder
                                    .withAuthentication(authentication)
                            );

                            // security context est propage dans les thread 
                            // mvc un thread et un security context local 
        }


}


