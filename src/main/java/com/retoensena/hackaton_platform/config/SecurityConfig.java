package com.retoensena.hackaton_platform.config;

import com.retoensena.hackaton_platform.services.CustomUserDetailsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    private CustomUserDetailsService userDetailsService;

    // 1. Definimos el codificador de contraseñas
    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // 2. Configuramos el proveedor de autenticación
    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        // Pasamos directamente el 'userDetailsService' al constructor
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider(userDetailsService);

        // El encoder se sigue poniendo igual
        authProvider.setPasswordEncoder(passwordEncoder());

        return authProvider;
    }

    // 3. Definimos el filtro de seguridad (quién entra a qué)
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        // Rutas públicas (no necesitan login)
                        .requestMatchers("/", "/login", "/registro", "/registrar", "/css/**", "/js/**", "/imagenes/**").permitAll()

                        // CORREGIDO: Cambiamos .hasAuthority("ROLE_MENTOR") por .hasRole("MENTOR")
                        .requestMatchers("/admin/**").hasRole("MENTOR")

                        // El resto requiere estar logueado
                        .anyRequest().authenticated()
                )
                .formLogin(login -> login
                        .loginPage("/login")
                        .loginProcessingUrl("/login")
                        .defaultSuccessUrl("/dashboard", true)
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutSuccessUrl("/")
                        .permitAll()
                )
                .csrf(AbstractHttpConfigurer::disable);

        return http.build();
    }
}