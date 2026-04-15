package com.urbanissue.tracker.config;
 
import com.urbanissue.tracker.security.JwtAuthenticationFilter;

import com.urbanissue.tracker.security.UserDetailsServiceImpl;

import org.springframework.context.annotation.Bean;

import org.springframework.context.annotation.Configuration;

import org.springframework.security.authentication.AuthenticationManager;

import org.springframework.security.authentication.dao.DaoAuthenticationProvider;

import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;

import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;

import org.springframework.security.config.annotation.web.builders.HttpSecurity;

import org.springframework.security.config.http.SessionCreationPolicy;

import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.security.web.SecurityFilterChain;

import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
 
@Configuration

@EnableMethodSecurity

public class SecurityConfig {
 
    private final UserDetailsServiceImpl userDetailsService;

    private final JwtAuthenticationFilter jwtAuthFilter;

    private final PasswordEncoder passwordEncoder;
 
    public SecurityConfig(UserDetailsServiceImpl userDetailsService,

                          JwtAuthenticationFilter jwtAuthFilter,

                          PasswordEncoder passwordEncoder) {

        this.userDetailsService = userDetailsService;

        this.jwtAuthFilter = jwtAuthFilter;

        this.passwordEncoder = passwordEncoder;

    }
 
    @Bean

    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        http

            .csrf(csrf -> csrf.disable())

            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

            .authorizeHttpRequests(auth -> auth

                // Auth endpoints

                .requestMatchers("/api/auth/**").permitAll()
                .requestMatchers("/api/public/**").permitAll()
                

                // Swagger UI

                .requestMatchers(

                    "/swagger-ui/**",

                    "/swagger-ui.html",

                    "/v3/api-docs/**",

                    "/v3/api-docs",

                    "/api-docs/**",

                    "/api-docs",

                    "/swagger-resources/**",

                    "/webjars/**"

                ).permitAll()

                // File uploads

                .requestMatchers("/api/uploads/**").permitAll()

                // Everything else

                .anyRequest().authenticated()

            )

            .authenticationProvider(authenticationProvider())

            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);
 
        return http.build();

    }
 
    @Bean

    public DaoAuthenticationProvider authenticationProvider() {

        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();

        provider.setUserDetailsService(userDetailsService);

        provider.setPasswordEncoder(passwordEncoder);

        return provider;

    }
 
    @Bean

    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {

        return config.getAuthenticationManager();

    }

}
 