package com.museo.smithsonian.config;

import java.math.BigDecimal;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;

import com.museo.smithsonian.entity.Producto;
import com.museo.smithsonian.entity.Rol;
import com.museo.smithsonian.entity.Usuario;
import com.museo.smithsonian.enums.RolNombre;
import com.museo.smithsonian.repository.ProductoRepository;
import com.museo.smithsonian.repository.RolRepository;
import com.museo.smithsonian.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner inicializarRoles(
            RolRepository rolRepository,
            UsuarioRepository usuarioRepository,
            ProductoRepository productoRepository,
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

            inicializarProductosEjemplo(productoRepository);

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

            System.out.println("Datos iniciales cargados correctamente.");
        };
    }

    private void inicializarProductosEjemplo(ProductoRepository productoRepository) {
        if (!productoRepository.findAll().isEmpty()) {
            return;
        }

        agregarProducto(productoRepository,
                "Réplica de astronauta",
                "Figura coleccionable inspirada en el programa espacial estadounidense.",
                "24.50", 30);
        agregarProducto(productoRepository,
                "Postal del Museo Smithsonian",
                "Postal ilustrada de los edificios y colecciones del museo.",
                "3.99", 100);
        agregarProducto(productoRepository,
                "Libro de historia natural",
                "Guía ilustrada sobre fósiles, minerales y biodiversidad.",
                "18.75", 25);
        agregarProducto(productoRepository,
                "Imán de dinosaurio",
                "Imán decorativo con una ilustración de dinosaurio.",
                "6.50", 50);
        agregarProducto(productoRepository,
                "Taza conmemorativa Smithsonian",
                "Taza de cerámica con el logotipo conmemorativo del museo.",
                "12.00", 40);

        System.out.println("Productos iniciales creados correctamente.");
    }

    private void agregarProducto(
            ProductoRepository productoRepository,
            String nombre,
            String descripcion,
            String precio,
            int stock) {

        Producto producto = new Producto();
        producto.setNombre(nombre);
        producto.setDescripcion(descripcion);
        producto.setPrecio(new BigDecimal(precio));
        producto.setStock(stock);
        producto.setActivo(true);
        productoRepository.save(producto);
    }
}
