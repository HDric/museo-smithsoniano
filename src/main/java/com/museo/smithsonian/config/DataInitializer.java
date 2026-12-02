package com.museo.smithsonian.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.museo.smithsonian.entity.Rol;
import com.museo.smithsonian.enums.RolNombre;
import com.museo.smithsonian.repository.RolRepository;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner inicializarRoles(
            RolRepository rolRepository) {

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

            System.out.println("Roles inicializados correctamente.");
        };
    }
}
