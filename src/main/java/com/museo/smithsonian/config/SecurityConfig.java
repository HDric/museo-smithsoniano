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
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;

import com.museo.smithsonian.repository.UsuarioRepository;
import com.museo.smithsonian.service.BitacoraService;
import com.museo.smithsonian.util.ClienteIpResolver;

@Configuration
public class SecurityConfig {

    private final UsuarioRepository usuarioRepository;
    private final BitacoraService bitacoraService;

    public SecurityConfig(UsuarioRepository usuarioRepository, BitacoraService bitacoraService) {
        this.usuarioRepository = usuarioRepository;
        this.bitacoraService = bitacoraService;
    }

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
                    "/museo-smithsoniano",
                    "/exposiciones",
                    "/exposiciones/**",
                    "/colecciones",
                    "/colecciones/**",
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

            // Si la sesión expiró, enviar al usuario al inicio de sesión.
            .exceptionHandling(exceptions -> exceptions
                .authenticationEntryPoint(
                    new LoginUrlAuthenticationEntryPoint("/login")))

            // Configuración de sesiones
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
                .sessionFixation(fixation -> fixation.changeSessionId())
            )

            // Configuración del cierre de sesión
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessHandler((request, response, authentication) -> {
                    if (authentication != null) {
                        usuarioRepository.findByCorreo(authentication.getName()).ifPresent(usuario ->
                                bitacoraService.registrarAccion(
                                        "LOGOUT",
                                        "El usuario cerró la sesión",
                                        ClienteIpResolver.resolver(request),
                                        usuario
                                )
                        );
                    }
                    response.sendRedirect("/login?logout");
                })
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
            )

            // Mantenemos habilitada la protección CSRF
            .csrf(Customizer.withDefaults());

        return http.build();
    }
}
