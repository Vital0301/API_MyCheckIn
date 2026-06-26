package com.MyCheckIn.api_mycheckin.config.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    private final SecurityFilter securityFilter;

    public SecurityConfig(SecurityFilter securityFilter) {
        this.securityFilter = securityFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
                .csrf(csrf -> csrf.disable())

                .headers(headers ->
                        headers.frameOptions(frame -> frame.disable())
                )

                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )

                .authorizeHttpRequests(auth -> auth

                        /*
                         * H2
                         */

                        .requestMatchers("/h2-console/**").permitAll()

                        /*
                         * AUTENTICAÇÃO
                         */

                        .requestMatchers(HttpMethod.POST, "/auth/login").permitAll()
                        .requestMatchers(HttpMethod.POST, "/auth/registrar").permitAll()

                        /*
                         * FUNCIONÁRIO
                         */

                        .requestMatchers(HttpMethod.GET, "/checkins/meus")
                        .hasAnyRole("FUNCIONARIO", "GERENTE", "ADMIN")

                        .requestMatchers(HttpMethod.GET, "/checkins/disponibilidade")
                        .hasRole("FUNCIONARIO")

                        .requestMatchers(HttpMethod.POST, "/checkins")
                        .hasRole("FUNCIONARIO")

                        .requestMatchers(HttpMethod.POST, "/checkins/*/cancelar-funcionario")
                        .hasRole("FUNCIONARIO")

                        .requestMatchers(HttpMethod.POST, "/checkins/*/confirmar")
                        .hasRole("FUNCIONARIO")

                        /*
                         * GERENTE
                         */

                        .requestMatchers(HttpMethod.POST, "/checkins/*/cancelar-gerente")
                        .hasRole("GERENTE")

                        /*
                         * USUÁRIOS
                         */

                        .requestMatchers(HttpMethod.GET, "/usuarios/gerentes/ativos")
                        .hasRole("FUNCIONARIO")

                        /*
                         * ADMIN
                         */

                        .requestMatchers("/admin/**")
                        .hasRole("ADMIN")

                        /*
                         * TODO O RESTANTE PRECISA ESTAR AUTENTICADO
                         */

                        .anyRequest().authenticated()

                )

                .addFilterBefore(
                        securityFilter,
                        UsernamePasswordAuthenticationFilter.class
                );

        return http.build();
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration configuration
    ) throws Exception {
        return configuration.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

}