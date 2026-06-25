package com.MyCheckIn.api_mycheckin.config.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

    private final SecurityFilter securityFilter;

    public SecurityConfig(SecurityFilter securityFilter) {
        this.securityFilter = securityFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                .cors(cors -> {})
                .csrf(csrf -> csrf.disable())

                // 🔴 NECESSÁRIO PARA H2 CONSOLE
                .headers(headers -> headers.frameOptions(frame -> frame.disable()))

                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                .authorizeHttpRequests(auth -> auth

                        // 🔓 H2 CONSOLE (IMPORTANTE)
                        .requestMatchers("/h2-console/**").permitAll()

                        // públicas
                        .requestMatchers("/auth/**").permitAll()

                        // admin
                        .requestMatchers("/admin/**").hasRole("ADMIN")

                        // usuários autenticados
                        .requestMatchers(HttpMethod.GET, "/usuarios/gerentes/ativos")
                        .hasAnyRole("FUNCIONARIO", "GERENTE", "ADMIN")

                        // check-ins
                        .requestMatchers(HttpMethod.POST, "/checkins").hasRole("FUNCIONARIO")
                        .requestMatchers(HttpMethod.GET, "/checkins/meus")
                        .hasAnyRole("FUNCIONARIO", "GERENTE")

                        .requestMatchers(HttpMethod.POST, "/checkins/*/cancelar-funcionario")
                        .hasRole("FUNCIONARIO")

                        .requestMatchers(HttpMethod.POST, "/checkins/*/cancelar-gerente")
                        .hasRole("GERENTE")

                        .requestMatchers(HttpMethod.POST, "/checkins/*/confirmar")
                        .hasRole("FUNCIONARIO")

                        .anyRequest().authenticated()
                )

                .addFilterBefore(securityFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}