package com.euphorie.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;  // object of configuration
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.euphorie.jwt_commun.service.JwtDecoderService;
import com.euphorie.jwt_commun.service.JwtEncoderService;
import com.euphorie.jwt_commun.ServletAuthenticationEntryPoint;
import com.euphorie.jwt_commun.config.JwtDecoderConfig;
import com.euphorie.jwt_commun.config.JwtEncoderConfig;
import com.euphorie.jwt_commun.filters.JwtServletAuthenticationFilter;
import jakarta.servlet.DispatcherType;

@Configuration
@EnableMethodSecurity
@Import({
    JwtEncoderService.class,
    JwtEncoderConfig.class,
    JwtDecoderService.class,
    JwtDecoderConfig.class,
    ServletAuthenticationEntryPoint.class,
})
public class SecurityConfig {
    
   
  
    @Bean
    public SecurityFilterChain securityFilterChain(
        HttpSecurity http,
        OAuth2SuccessHandler successHandler,
        CookieAuthorizationRequestRepository cookieAuthorizationRequestRepository,
        JwtDecoderService jwtDecoderService,
        ServletAuthenticationEntryPoint authenticationEntryPoint
    ) throws Exception {
        return http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session
                    .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                .addFilterBefore(
                    new JwtServletAuthenticationFilter(jwtDecoderService),
                    UsernamePasswordAuthenticationFilter.class
                )
                .oauth2Login(oauth -> oauth
                    .authorizationEndpoint(endpoint -> endpoint
                        .authorizationRequestRepository(cookieAuthorizationRequestRepository)
                    )//où et comment stocker temporairement la demande d'autorisation OAuth2(OAuth2AuthorizationRequest)
                    .successHandler(successHandler)
                )
                .exceptionHandling(config -> config
                    .authenticationEntryPoint(authenticationEntryPoint)
                )
                .authorizeHttpRequests(config -> config 
                    .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll() // /error en interne 
        
                    .requestMatchers("/auth/**",
                                    "/oauth2/**",
                                    "/login/oauth2/**",
                                    "/swagger-ui/**",
                                    "/api-docs/**",// /error c'est interne et externe
                                    "/actuator/**")
                                    .permitAll()
                    .anyRequest().denyAll()
                )
                .build();
        
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }


    @Bean
    public ObjectMapper objectMapper() {
        return new ObjectMapper();
    }

}