package com.museo.smithsonian.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.museo.smithsonian.entity.Compra;
import com.museo.smithsonian.entity.DetalleCompra;
import com.museo.smithsonian.entity.Producto;
import com.museo.smithsonian.entity.Usuario;
import com.museo.smithsonian.repository.CompraRepository;
import com.museo.smithsonian.repository.DetalleCompraRepository;
import com.museo.smithsonian.repository.ProductoRepository;

@ExtendWith(MockitoExtension.class)
class CompraServiceTest {

    @Mock
    private CompraRepository compraRepository;

    @Mock
    private DetalleCompraRepository detalleCompraRepository;

    @Mock
    private ProductoRepository productoRepository;

    @Mock
    private BitacoraService bitacoraService;

    @InjectMocks
    private CompraService compraService;

    @Test
    void registrarCompraUsesDatabasePriceAndReducesStock() {
        Producto producto = producto(10L, "Figura", "3.25", 8);
        when(productoRepository.findByIdForUpdate(10L)).thenReturn(Optional.of(producto));
        when(compraRepository.save(any(Compra.class))).thenAnswer(invocation -> {
            Compra compra = invocation.getArgument(0);
            compra.setId(42L);
            return compra;
        });

        DetalleCompra linea = new DetalleCompra();
        Producto referencia = new Producto();
        referencia.setId(10L);
        linea.setProducto(referencia);
        linea.setCantidad(2);

        Compra compra = compraService.registrarCompra(
                new Usuario(), List.of(linea), "127.0.0.1");

        assertEquals(new BigDecimal("6.50"), compra.getTotal());
        assertEquals(6, producto.getStock());

        ArgumentCaptor<DetalleCompra> detalleCaptor =
                ArgumentCaptor.forClass(DetalleCompra.class);
        verify(detalleCompraRepository).save(detalleCaptor.capture());
        assertEquals(2, detalleCaptor.getValue().getCantidad());
        assertEquals(new BigDecimal("3.25"), detalleCaptor.getValue().getPrecioUnitario());
        assertEquals(new BigDecimal("6.50"), detalleCaptor.getValue().getSubtotal());
        verify(productoRepository).findByIdForUpdate(10L);
    }

    @Test
    void registrarCompraRejectsInsufficientStockBeforePersisting() {
        Producto producto = producto(10L, "Figura", "3.25", 1);
        when(productoRepository.findByIdForUpdate(10L)).thenReturn(Optional.of(producto));

        DetalleCompra linea = new DetalleCompra();
        Producto referencia = new Producto();
        referencia.setId(10L);
        linea.setProducto(referencia);
        linea.setCantidad(2);

        assertThrows(IllegalArgumentException.class, () ->
                compraService.registrarCompra(
                        new Usuario(), List.of(linea), "127.0.0.1"));

        verify(compraRepository, never()).save(any(Compra.class));
        verify(detalleCompraRepository, never()).save(any(DetalleCompra.class));
        verify(productoRepository, never()).save(any(Producto.class));
    }

    @Test
    void registrarCompraRejectsCombinedDuplicateLinesExceedingStock() {
        Producto producto = producto(10L, "Figura", "3.25", 3);
        when(productoRepository.findByIdForUpdate(10L)).thenReturn(Optional.of(producto));

        DetalleCompra primeraLinea = linea(10L, 2);
        DetalleCompra segundaLinea = linea(10L, 2);

        assertThrows(IllegalArgumentException.class, () ->
                compraService.registrarCompra(
                        new Usuario(), List.of(primeraLinea, segundaLinea), "127.0.0.1"));

        verify(compraRepository, never()).save(any(Compra.class));
    }

    private Producto producto(Long id, String nombre, String precio, int stock) {
        Producto producto = new Producto();
        producto.setId(id);
        producto.setNombre(nombre);
        producto.setPrecio(new BigDecimal(precio));
        producto.setStock(stock);
        producto.setActivo(true);
        return producto;
    }

    private DetalleCompra linea(Long productoId, int cantidad) {
        Producto producto = new Producto();
        producto.setId(productoId);
        DetalleCompra detalle = new DetalleCompra();
        detalle.setProducto(producto);
        detalle.setCantidad(cantidad);
        return detalle;
    }
}
