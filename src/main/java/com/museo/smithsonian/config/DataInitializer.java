package com.museo.smithsonian.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;

import com.museo.smithsonian.entity.Rol;
import com.museo.smithsonian.entity.Usuario;
import com.museo.smithsonian.enums.RolNombre;
import com.museo.smithsonian.repository.RolRepository;
import com.museo.smithsonian.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner inicializarRoles(
            RolRepository rolRepository,
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            Environment environment) {

        return args -> {

            // Crear rol ADMINISTRADOR
            if (rolRepository.findByNombre(
                    RolNombre.ADMINISTRADOR).isEmpty()) {

                rolRepository.save(
                        new Rol(RolNombre.ADMINISTRADOR));
            }

            // Crear rol EMPLEADO
            if (rolRepository.findByNombre(
                    RolNombre.EMPLEADO).isEmpty()) {

                rolRepository.save(
                        new Rol(RolNombre.EMPLEADO));
            }

            // Crear rol CLIENTE
            if (rolRepository.findByNombre(
                    RolNombre.CLIENTE).isEmpty()) {

                rolRepository.save(
                        new Rol(RolNombre.CLIENTE));
            }

            String administradorCorreo = environment.getProperty(
                    "MUSEO_ADMIN_EMAIL", "admin@museo.local");
            String administradorPassword = environment.getProperty(
                    "MUSEO_ADMIN_PASSWORD");

            if (!usuarioRepository.existsByCorreo(administradorCorreo)) {
                if (administradorPassword == null || administradorPassword.isBlank()) {
                    System.out.println(
                            "ADVERTENCIA: No existe el administrador inicial y MUSEO_ADMIN_PASSWORD no está configurada.");
                } else {
                    Rol rolAdministrador = rolRepository.findByNombre(RolNombre.ADMINISTRADOR)
                            .orElseThrow();

                    Usuario administrador = new Usuario();
                    administrador.setNombres("Administrador");
                    administrador.setApellidos("Museo");
                    administrador.setCorreo(administradorCorreo);
                    administrador.setPassword(passwordEncoder.encode(administradorPassword));
                    administrador.setRol(rolAdministrador);
                    administrador.setActivo(true);
                    administrador.setBloqueado(false);
                    usuarioRepository.save(administrador);

                    System.out.println("Administrador inicial creado: " + administradorCorreo);
                }
            }

            System.out.println("Roles inicializados correctamente.");
        };
    }
}
