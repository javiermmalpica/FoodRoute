package com.foodroute.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
                // Activar la protección CSRF
                .csrf(Customizer.withDefaults())

                // Mantener el sistema de acceso actual
                .authorizeHttpRequests(auth -> auth
                        .anyRequest().permitAll()
                )

                // Desactivar el formulario de login predeterminado
                .formLogin(form -> form.disable())

                // Desactivar la autenticación HTTP Basic
                .httpBasic(basic -> basic.disable())

                // Mantener nuestro propio sistema de logout
                .logout(logout -> logout.disable());

        return http.build();
    }
}