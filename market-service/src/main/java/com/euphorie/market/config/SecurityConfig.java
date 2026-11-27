package com.euphorie.market.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.euphorie.jwt_commun.ServletAuthenticationEntryPoint;
import com.euphorie.jwt_commun.config.JwtDecoderConfig;
import com.euphorie.jwt_commun.filters.JwtServletAuthenticationFilter;
import com.euphorie.jwt_commun.service.JwtDecoderService;

import jakarta.servlet.DispatcherType;

@Configuration

@EnableMethodSecurity
@Import({
    JwtDecoderService.class,
    JwtDecoderConfig.class,
    ServletAuthenticationEntryPoint.class,
})
public class SecurityConfig {


    @Bean
    public SecurityFilterChain securityFilterChain(
        HttpSecurity http,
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
                .exceptionHandling(config -> config
                    .authenticationEntryPoint(authenticationEntryPoint)
                )
                .authorizeHttpRequests(config -> config 
                    .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll() // /error en interne 
        
                    .requestMatchers("/swagger-ui/**",
                                    "/api-docs/**",// /error c'est interne et externe
                                    "/actuator/**")
                                    .permitAll()
                    .anyRequest().authenticated()
                )
                .build();
        
    }
}
