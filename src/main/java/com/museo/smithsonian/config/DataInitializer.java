package com.museo.smithsonian.config;

import java.math.BigDecimal;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;

import com.museo.smithsonian.entity.Producto;
import com.museo.smithsonian.entity.Coleccion;
import com.museo.smithsonian.entity.Exposicion;
import com.museo.smithsonian.entity.Rol;
import com.museo.smithsonian.entity.Usuario;
import com.museo.smithsonian.enums.RolNombre;
import com.museo.smithsonian.repository.ColeccionRepository;
import com.museo.smithsonian.repository.ExposicionRepository;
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
            ColeccionRepository coleccionRepository,
            ExposicionRepository exposicionRepository,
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
            inicializarCatalogoSmithsonian(coleccionRepository, exposicionRepository);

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

    private void inicializarCatalogoSmithsonian(
            ColeccionRepository coleccionRepository,
            ExposicionRepository exposicionRepository) {

        agregarColeccionSiNoExiste(
                coleccionRepository,
                "Aviación histórica del National Air and Space Museum",
                "National Air and Space Museum",
                "Explora aeronaves y objetos que cuentan la historia de la aviación. "
                        + "Entre sus piezas más emblemáticas está el Wright Flyer de 1903, "
                        + "el avión con el que Wilbur y Orville Wright realizaron su primer vuelo propulsado.",
                "https://images.unsplash.com/photo-1436491865332-7a61a109cc05?auto=format&fit=crop&w=1200&q=85");
        agregarColeccionSiNoExiste(
                coleccionRepository,
                "Exploración espacial del National Air and Space Museum",
                "National Air and Space Museum",
                "Una selección de objetos que documentan la exploración del espacio, "
                        + "desde los primeros vuelos espaciales hasta las misiones Apolo.",
                "https://images.unsplash.com/photo-1446776811953-b23d57bd21aa?auto=format&fit=crop&w=1200&q=85");
        agregarColeccionSiNoExiste(
                coleccionRepository,
                "Historia estadounidense del National Museum of American History",
                "National Museum of American History",
                "Objetos que narran la historia y la cultura de Estados Unidos. "
                        + "Sus fondos incluyen piezas emblemáticas como la bandera "
                        + "Star-Spangled Banner y objetos de la vida cotidiana.",
                "https://images.unsplash.com/photo-1564399579883-451a5d44ec08?auto=format&fit=crop&w=1200&q=85");

        agregarExposicionSiNoExiste(
                exposicionRepository,
                "The Wright Brothers & The Invention of the Aerial Age",
                "La exposición cuenta quiénes fueron Wilbur y Orville Wright, "
                        + "cómo desarrollaron su invento y cómo reaccionó el mundo. "
                        + "En el centro de la galería se encuentra el Wright Flyer original de 1903.",
                null,
                "https://images.unsplash.com/photo-1524591652733-73fa1ae7b5ee?auto=format&fit=crop&w=1200&q=85");
        agregarExposicionSiNoExiste(
                exposicionRepository,
                "Nation of Speed",
                "Recorre la búsqueda de velocidad en la tierra, el mar, el aire y el espacio, "
                        + "y cómo esa búsqueda ha influido en la tecnología y la cultura.",
                null,
                "https://images.unsplash.com/photo-1503736334956-4c8f8e92946d?auto=format&fit=crop&w=1200&q=85");
        agregarExposicionSiNoExiste(
                exposicionRepository,
                "One World Connected",
                "Explora cómo la aviación y los vuelos espaciales transformaron la manera "
                        + "de conectar lugares distantes y de comprender la Tierra como un hogar compartido.",
                null,
                "https://images.unsplash.com/photo-1451187580459-43490279c0fa?auto=format&fit=crop&w=1200&q=85");
    }

    private void agregarColeccionSiNoExiste(
            ColeccionRepository coleccionRepository,
            String nombre,
            String categoria,
            String descripcion,
            String imagenUrl) {

        if (coleccionRepository.existsByNombre(nombre)) {
            coleccionRepository.findAll().stream()
                    .filter(coleccion -> nombre.equals(coleccion.getNombre()))
                    .forEach(coleccion -> {
                        if (coleccion.getImagenUrl() == null || coleccion.getImagenUrl().isBlank()) {
                            coleccion.setImagenUrl(imagenUrl);
                            coleccionRepository.save(coleccion);
                        }
                    });
            return;
        }

        Coleccion coleccion = new Coleccion();
        coleccion.setNombre(nombre);
        coleccion.setCategoria(categoria);
        coleccion.setDescripcion(descripcion);
        coleccion.setImagenUrl(imagenUrl);
        coleccion.setActiva(true);
        coleccionRepository.save(coleccion);
    }

    private void agregarExposicionSiNoExiste(
            ExposicionRepository exposicionRepository,
            String titulo,
            String descripcion,
            String ubicacion,
            String imagenUrl) {

        if (exposicionRepository.existsByTitulo(titulo)) {
            exposicionRepository.findAll().stream()
                    .filter(exposicion -> titulo.equals(exposicion.getTitulo()))
                    .forEach(exposicion -> {
                        if (exposicion.getImagenUrl() == null || exposicion.getImagenUrl().isBlank()) {
                            exposicion.setImagenUrl(imagenUrl);
                            exposicionRepository.save(exposicion);
                        }
                    });
            return;
        }

        Exposicion exposicion = new Exposicion();
        exposicion.setTitulo(titulo);
        exposicion.setDescripcion(descripcion);
        exposicion.setUbicacion(ubicacion);
        exposicion.setImagenUrl(imagenUrl);
        exposicion.setActiva(true);
        exposicionRepository.save(exposicion);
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
