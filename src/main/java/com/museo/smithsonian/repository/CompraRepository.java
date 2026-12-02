package com.museo.smithsonian.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.museo.smithsonian.entity.Compra;

@Repository
public interface CompraRepository extends JpaRepository<Compra, Long> {

    List<Compra> findByUsuarioId(Long usuarioId);

    List<Compra> findByFechaCompraBetween(
            LocalDateTime fechaInicio,
            LocalDateTime fechaFin
    );

    List<Compra> findByUsuarioIdOrderByFechaCompraDesc(Long usuarioId);

}
