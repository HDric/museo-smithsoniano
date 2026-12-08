package com.museo.smithsonian.service;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.museo.smithsonian.entity.Compra;
import com.museo.smithsonian.entity.DetalleCompra;
import com.museo.smithsonian.entity.Producto;
import com.museo.smithsonian.entity.Usuario;
import com.museo.smithsonian.enums.EstadoCompra;
import com.museo.smithsonian.repository.CompraRepository;
import com.museo.smithsonian.repository.DetalleCompraRepository;
import com.museo.smithsonian.repository.ProductoRepository;

@Service
@Transactional
public class CompraService {

    private final CompraRepository compraRepository;
    private final DetalleCompraRepository detalleCompraRepository;
    private final ProductoRepository productoRepository;
    private final BitacoraService bitacoraService;

    public CompraService(
            CompraRepository compraRepository,
            DetalleCompraRepository detalleCompraRepository,
            ProductoRepository productoRepository,
            BitacoraService bitacoraService) {

        this.compraRepository = compraRepository;
        this.detalleCompraRepository = detalleCompraRepository;
        this.productoRepository = productoRepository;
        this.bitacoraService = bitacoraService;
    }

    // Registrar una nueva compra
    public Compra registrarCompra(
            Usuario usuario,
            List<DetalleCompra> detalles,
            String ipCliente) {

        if (usuario == null) {
            throw new IllegalArgumentException("El usuario es obligatorio.");
        }

        if (detalles == null || detalles.isEmpty()) {
            throw new IllegalArgumentException("La compra debe contener productos.");
        }

        Map<Long, Integer> cantidadesPorProducto = new LinkedHashMap<>();
        BigDecimal total = BigDecimal.ZERO;

        for (DetalleCompra detalle : detalles) {

            if (detalle == null || detalle.getProducto() == null ||
                    detalle.getProducto().getId() == null) {
                throw new IllegalArgumentException("Producto no válido.");
            }

            if (detalle.getCantidad() == null || detalle.getCantidad() < 0) {
                throw new IllegalArgumentException("La cantidad no puede ser negativa.");
            }

            if (detalle.getCantidad() == 0) {
                continue;
            }

            Long productoId = detalle.getProducto().getId();
            int cantidad;
            try {
                cantidad = Math.addExact(
                        cantidadesPorProducto.getOrDefault(productoId, 0),
                        detalle.getCantidad());
            } catch (ArithmeticException e) {
                throw new IllegalArgumentException("La cantidad solicitada es demasiado grande.", e);
            }

            cantidadesPorProducto.put(productoId, cantidad);
        }

        if (cantidadesPorProducto.isEmpty()) {
            throw new IllegalArgumentException("Selecciona al menos un producto.");
        }

        Map<Long, Producto> productos = new LinkedHashMap<>();
        for (Map.Entry<Long, Integer> linea : cantidadesPorProducto.entrySet()) {
            Producto producto = productoRepository.findByIdForUpdate(linea.getKey())
                    .orElseThrow(() ->
                            new IllegalArgumentException("Producto no encontrado."));

            if (!Boolean.TRUE.equals(producto.getActivo())) {
                throw new IllegalArgumentException("El producto no está disponible.");
            }
            
            if (producto.getStock() == null || producto.getStock() < 0) {
                throw new IllegalArgumentException(
                    "El stock del producto no es válido: " + producto.getNombre()
                );
            }

            if (producto.getPrecio() == null || producto.getPrecio().compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException(
                    "El precio del producto no es válido: " + producto.getNombre()
                );
            }

            if (producto.getStock() < linea.getValue()) {
                throw new IllegalArgumentException(
                        "Stock insuficiente para: " + producto.getNombre());
            }

            productos.put(linea.getKey(), producto);
            total = total.add(producto.getPrecio()
                    .multiply(BigDecimal.valueOf(linea.getValue())));
        }

        Compra compra = new Compra();
        compra.setUsuario(usuario);
        compra.setEstado(EstadoCompra.PENDIENTE);
        compra.setTotal(total);
        compra = compraRepository.save(compra);

        for (Map.Entry<Long, Integer> linea : cantidadesPorProducto.entrySet()) {
            Producto producto = productos.get(linea.getKey());
            Integer cantidad = linea.getValue();
            BigDecimal precio = producto.getPrecio();
            BigDecimal subtotal = precio.multiply(BigDecimal.valueOf(cantidad));

            DetalleCompra detalle = new DetalleCompra();
            detalle.setCompra(compra);
            detalle.setProducto(producto);
            detalle.setCantidad(cantidad);
            detalle.setPrecioUnitario(precio);
            detalle.setSubtotal(subtotal);
            detalleCompraRepository.save(detalle);

            producto.setStock(producto.getStock() - cantidad);
            productoRepository.save(producto);
        }

        compra = compraRepository.save(compra);

        bitacoraService.registrarAccion(
                "REGISTRO_COMPRA",
                "Se registró la compra con ID: " + compra.getId(),
                ipCliente,
                usuario
        );

        return compra;
    }

    // Consultar todas las compras
    @Transactional(readOnly = true)
    public List<Compra> listarCompras() {
        return compraRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Page<Compra> listarCompras(Pageable pageable) {
        return compraRepository.findAll(pageable);
    }

    // Consultar el historial de compras de un cliente
    @Transactional(readOnly = true)
    public List<Compra> listarComprasPorUsuario(Long usuarioId) {
        return compraRepository.findByUsuarioIdOrderByFechaCompraDesc(usuarioId);
    }

    @Transactional(readOnly = true)
    public Page<Compra> listarComprasPorUsuario(Long usuarioId, Pageable pageable) {
        return compraRepository.findByUsuarioIdOrderByFechaCompraDesc(usuarioId, pageable);
    }

    // Consultar compras entre dos fechas
    @Transactional(readOnly = true)
    public List<Compra> listarComprasPorFechas(
            java.time.LocalDateTime inicio,
            java.time.LocalDateTime fin) {

        return compraRepository.findByFechaCompraBetween(inicio, fin);
    }

    @Transactional(readOnly = true)
    public Page<Compra> listarComprasPorFechas(
            java.time.LocalDateTime inicio,
            java.time.LocalDateTime fin,
            Pageable pageable) {
        return compraRepository.findByFechaCompraBetween(inicio, fin, pageable);
    }

    // Buscar una compra por su identificador
    @Transactional(readOnly = true)
    public Compra buscarPorId(Long id) {
        return compraRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Compra no encontrada."));
    }
}
