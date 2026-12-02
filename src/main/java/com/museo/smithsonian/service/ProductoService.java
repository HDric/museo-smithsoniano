package com.museo.smithsonian.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.museo.smithsonian.entity.Producto;
import com.museo.smithsonian.entity.Usuario;
import com.museo.smithsonian.repository.ProductoRepository;

@Service
@Transactional
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final BitacoraService bitacoraService;

    public ProductoService(
            ProductoRepository productoRepository,
            BitacoraService bitacoraService) {

        this.productoRepository = productoRepository;
        this.bitacoraService = bitacoraService;
    }

    // Registrar un producto
    public Producto registrarProducto(
            Producto producto,
            Usuario usuario,
            String ipCliente) {

        validarProducto(producto);

        producto.setActivo(true);

        Producto guardado = productoRepository.save(producto);

        bitacoraService.registrarAccion(
                "REGISTRO_PRODUCTO",
                "Se registró el producto: " + guardado.getNombre(),
                ipCliente,
                usuario
        );

        return guardado;
    }

    // Actualizar un producto
    public Producto actualizarProducto(
            Long id,
            Producto datos,
            Usuario usuario,
            String ipCliente) {

        validarProducto(datos);

        Producto producto = productoRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Producto no encontrado."));

        producto.setNombre(datos.getNombre());
        producto.setDescripcion(datos.getDescripcion());
        producto.setPrecio(datos.getPrecio());
        producto.setStock(datos.getStock());

        Producto actualizado = productoRepository.save(producto);

        bitacoraService.registrarAccion(
                "ACTUALIZACION_PRODUCTO",
                "Se actualizó el producto: " + actualizado.getNombre(),
                ipCliente,
                usuario
        );

        return actualizado;
    }

    // Desactivar un producto (eliminación lógica)
    public void desactivarProducto(
            Long id,
            Usuario usuario,
            String ipCliente) {

        Producto producto = productoRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Producto no encontrado."));

        producto.setActivo(false);

        productoRepository.save(producto);

        bitacoraService.registrarAccion(
                "DESACTIVACION_PRODUCTO",
                "Se desactivó el producto: " + producto.getNombre(),
                ipCliente,
                usuario
        );
    }

    // Activar un producto
    public void activarProducto(
            Long id,
            Usuario usuario,
            String ipCliente) {

        Producto producto = productoRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Producto no encontrado."));

        producto.setActivo(true);
        productoRepository.save(producto);

        bitacoraService.registrarAccion(
                "ACTIVACION_PRODUCTO",
                "Se activó el producto: " + producto.getNombre(),
                ipCliente,
                usuario
        );
    }

    // Listar productos activos
    @Transactional(readOnly = true)
    public List<Producto> listarProductosActivos() {
        return productoRepository.findByActivoTrue();
    }
    
 // Consultar todos los productos, activos e inactivos
    @Transactional(readOnly = true)
    public List<Producto> listarTodosLosProductos() {
        return productoRepository.findAll();
    }

    // Listar todos los productos
    @Transactional(readOnly = true)
    public List<Producto> listarTodos() {
        return productoRepository.findAll();
    }

    // Buscar productos por nombre
    @Transactional(readOnly = true)
    public List<Producto> buscarPorNombre(String nombre) {
        return productoRepository.findByNombreContainingIgnoreCase(nombre);
    }

    // Buscar un producto por ID
    @Transactional(readOnly = true)
    public Producto buscarPorId(Long id) {
        return productoRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Producto no encontrado."));
    }

    // Validar los datos del producto
    private void validarProducto(Producto producto) {

        if (producto == null) {
            throw new IllegalArgumentException("El producto es obligatorio.");
        }

        if (producto.getNombre() == null ||
                producto.getNombre().isBlank()) {
            throw new IllegalArgumentException("El nombre es obligatorio.");
        }

        if (producto.getPrecio() == null ||
                producto.getPrecio().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El precio debe ser mayor que cero.");
        }

        if (producto.getStock() == null || producto.getStock() < 0) {
            throw new IllegalArgumentException("El stock no puede ser nulo ni negativo.");
        }
    }
}

