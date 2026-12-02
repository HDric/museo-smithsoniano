package com.museo.smithsonian.service;

import java.math.BigDecimal;
import java.util.List;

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

        Compra compra = new Compra();
        compra.setUsuario(usuario);
        compra.setEstado(EstadoCompra.PENDIENTE);
        compra.setTotal(BigDecimal.ZERO);

        compra = compraRepository.save(compra);

        BigDecimal total = BigDecimal.ZERO;

        for (DetalleCompra detalle : detalles) {

            if (detalle.getProducto() == null ||
                    detalle.getProducto().getId() == null) {
                throw new IllegalArgumentException("Producto no válido.");
            }

            if (detalle.getCantidad() <= 0) {
                throw new IllegalArgumentException("La cantidad debe ser mayor que cero.");
            }

            Producto producto = productoRepository.findById(
                    detalle.getProducto().getId())
                    .orElseThrow(() ->
                            new IllegalArgumentException("Producto no encontrado."));

            if (!Boolean.TRUE.equals(producto.getActivo())) {
                throw new IllegalArgumentException("El producto no está disponible.");
            }

            if (producto.getStock() < detalle.getCantidad()) {
                throw new IllegalArgumentException(
                        "Stock insuficiente para: " + producto.getNombre());
            }

            BigDecimal precio = producto.getPrecio();

            BigDecimal subtotal = precio.multiply(
                    BigDecimal.valueOf(detalle.getCantidad()));

            detalle.setCompra(compra);
            detalle.setProducto(producto);
            detalle.setPrecioUnitario(precio);
            detalle.setSubtotal(subtotal);

            detalleCompraRepository.save(detalle);

            producto.setStock(producto.getStock() - detalle.getCantidad());
            productoRepository.save(producto);

            total = total.add(subtotal);
        }

        compra.setTotal(total);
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

    // Consultar el historial de compras de un cliente
    @Transactional(readOnly = true)
    public List<Compra> listarComprasPorUsuario(Long usuarioId) {
        return compraRepository.findByUsuarioIdOrderByFechaCompraDesc(usuarioId);
    }

    // Consultar compras entre dos fechas
    @Transactional(readOnly = true)
    public List<Compra> listarComprasPorFechas(
            java.time.LocalDateTime inicio,
            java.time.LocalDateTime fin) {

        return compraRepository.findByFechaCompraBetween(inicio, fin);
    }

    // Buscar una compra por su identificador
    @Transactional(readOnly = true)
    public Compra buscarPorId(Long id) {
        return compraRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Compra no encontrada."));
    }
}
