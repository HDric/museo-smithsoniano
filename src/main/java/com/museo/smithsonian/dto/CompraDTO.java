package com.museo.smithsonian.dto;

import java.util.ArrayList;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

public class CompraDTO {

    @NotEmpty(message = "La compra debe contener al menos un producto.")
    @Valid
    private List<ProductoCompraDTO> productos = new ArrayList<>();

    public CompraDTO() {
    }

    public List<ProductoCompraDTO> getProductos() {
        return productos;
    }

    public void setProductos(List<ProductoCompraDTO> productos) {
        this.productos = productos;
    }

    // DTO interno para representar cada producto de la compra
    public static class ProductoCompraDTO {

        @NotNull(message = "El identificador del producto es obligatorio.")
        @Positive(message = "El identificador debe ser positivo.")
        private Long productoId;

        @NotNull(message = "La cantidad es obligatoria.")
        @PositiveOrZero(message = "La cantidad no puede ser negativa.")
        private Integer cantidad;

        public ProductoCompraDTO() {
        }

        public Long getProductoId() {
            return productoId;
        }

        public void setProductoId(Long productoId) {
            this.productoId = productoId;
        }

        public Integer getCantidad() {
            return cantidad;
        }

        public void setCantidad(Integer cantidad) {
            this.cantidad = cantidad;
        }
    }
}
