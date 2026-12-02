package com.museo.smithsonian.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration configuration) throws Exception {

        return configuration.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
            .authorizeHttpRequests(auth -> auth

                // Recursos y páginas públicas
                .requestMatchers(
                    "/",
                    "/index",
                    "/login",
                    "/registro",
                    "/registro/**",
                    "/css/**",
                    "/js/**",
                    "/images/**",
                    "/webjars/**",
                    "/error"
                ).permitAll()

                // Acceso exclusivo del administrador
                .requestMatchers("/admin/**")
                .hasRole("ADMINISTRADOR")

                // Acceso exclusivo del empleado
                .requestMatchers("/empleado/**")
                .hasRole("EMPLEADO")

                // Acceso exclusivo del cliente
                .requestMatchers("/cliente/**")
                .hasRole("CLIENTE")

                // Las demás rutas requieren autenticación
                .anyRequest().authenticated()
            )

            // Utilizamos nuestro AuthController para iniciar sesión
            .formLogin(form -> form.disable())

            // Desactivamos autenticación HTTP básica
            .httpBasic(basic -> basic.disable())

            // Configuración de sesiones
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
                .sessionFixation(fixation -> fixation.migrateSession())
            )

            // Configuración del cierre de sesión
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
            )

            // Mantenemos habilitada la protección CSRF
            .csrf(Customizer.withDefaults());

        return http.build();
    }
}
