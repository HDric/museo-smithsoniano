
package com.museo.smithsonian.repository;

import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import com.museo.smithsonian.entity.SolicitudCliente;
import com.museo.smithsonian.enums.EstadoSolicitud;

@Repository
public interface SolicitudClienteRepository extends JpaRepository<SolicitudCliente, Long> {

    @Override
    @EntityGraph(attributePaths = "usuario")
    List<SolicitudCliente> findAll();

    @EntityGraph(attributePaths = "usuario")
    List<SolicitudCliente> findByEstado(EstadoSolicitud estado);

    List<SolicitudCliente> findByUsuarioId(Long usuarioId);

    @EntityGraph(attributePaths = "usuario")
    List<SolicitudCliente> findByEstadoOrderByFechaSolicitudAsc(
            EstadoSolicitud estado
    );

    @EntityGraph(attributePaths = "usuario")
    Page<SolicitudCliente> findAll(Pageable pageable);

    @EntityGraph(attributePaths = "usuario")
    Page<SolicitudCliente> findByEstado(
            EstadoSolicitud estado,
            Pageable pageable);

}
