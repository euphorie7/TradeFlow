package com.euphorie.apiGateway.security.config;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.security.config.web.server.SecurityWebFiltersOrder;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.config.Customizer;
import com.euphorie.apiGateway.security.handlers.CustomAccessDeniedHandler;
import com.euphorie.apiGateway.security.handlers.CustomAuthenticationEntryPoint;
import com.euphorie.jwt_commun.config.JwtDecoderConfig;
import com.euphorie.jwt_commun.service.JwtDecoderService;

import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.context.NoOpServerSecurityContextRepository;
import org.springframework.web.cors.CorsConfiguration;

import com.euphorie.jwt_commun.filters.JwtReactiveAuthenticationFilter;


import org.springframework.web.cors.reactive.CorsConfigurationSource;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;

@Configuration
@EnableWebFluxSecurity 
@Import({
    JwtDecoderConfig.class,
    JwtDecoderService.class
})
public class SecurityConfig {
    
    @Bean
    public SecurityWebFilterChain  securityFilterChain(
        ServerHttpSecurity http,
        CustomAuthenticationEntryPoint authenticationEntryPoint,
        CustomAccessDeniedHandler accessDeniedHandler,
        JwtDecoderService jwtDecoderService
    ) throws Exception {
        return http
                .csrf(csrf -> csrf.disable())
                .cors(Customizer.withDefaults())
                .securityContextRepository(
                    NoOpServerSecurityContextRepository.getInstance()
                )
                .exceptionHandling(config -> config
                    .authenticationEntryPoint(authenticationEntryPoint)
                    .accessDeniedHandler(accessDeniedHandler)
                )
                .addFilterAt(
                    new JwtReactiveAuthenticationFilter(jwtDecoderService),
                    SecurityWebFiltersOrder.AUTHENTICATION
                )
                .authorizeExchange(config -> config
  
                        // // Accessible à tout le monde
                        // .requestMatchers("/auth/**").permitAll()

                        // // Accessible uniquement aux administrateurs
                       // .requestMatchers("/admin/**").hasRole("ADMIN")

                        // // Accessible aux utilisateurs et administrateurs
                        // .requestMatchers("/users/**").hasAnyRole("USER", "ADMIN")

                        // // Nécessite une permission précise
                        // .requestMatchers("/documents/**").hasAuthority("READ_DOCUMENTS")

                        // // Accessible uniquement aux utilisateurs authentifiés
                        // .requestMatchers("/profile/**").authenticated()

                        // // Interdit à tout le monde
                        // .requestMatchers("/private/**").denyAll()
                        
                    .pathMatchers(
                        "/auth/signin",
                        "/auth/signup"
                    ).permitAll()   
                    .pathMatchers(
                        "/oauth2/**",
                        "/login/oauth2/**"
                    ).permitAll()
                    .pathMatchers(
                        "/swagger-ui/**",
                        "/api-docs/**",
                        "/actuator/health"
                    ).permitAll()
                    .anyExchange().authenticated()                              
                )
                .build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();

        config.setAllowedOrigins(List.of("http://localhost:4200"));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source =
            new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", config);

        return source;
    }
}
