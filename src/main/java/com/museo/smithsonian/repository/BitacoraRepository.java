package com.museo.smithsonian.repository;

import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import com.museo.smithsonian.entity.Bitacora;

@Repository
public interface BitacoraRepository extends JpaRepository<Bitacora, Long> {

    @EntityGraph(attributePaths = "usuario")
    List<Bitacora> findByAccionContainingIgnoreCaseOrDescripcionContainingIgnoreCaseOrderByFechaHoraDescIdDesc(
            String accion,
            String descripcion);

    List<Bitacora> findByUsuarioId(Long usuarioId);

    @EntityGraph(attributePaths = "usuario")
    List<Bitacora> findAllByOrderByFechaHoraDescIdDesc();

    @EntityGraph(attributePaths = "usuario")
    Page<Bitacora> findAllByOrderByFechaHoraDescIdDesc(Pageable pageable);

    @EntityGraph(attributePaths = "usuario")
    Page<Bitacora> findByAccionContainingIgnoreCaseOrDescripcionContainingIgnoreCaseOrderByFechaHoraDescIdDesc(
            String accion,
            String descripcion,
            Pageable pageable);

}

