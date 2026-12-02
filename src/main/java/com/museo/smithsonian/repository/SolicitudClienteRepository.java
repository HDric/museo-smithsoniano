
package com.museo.smithsonian.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.museo.smithsonian.entity.SolicitudCliente;
import com.museo.smithsonian.enums.EstadoSolicitud;

@Repository
public interface SolicitudClienteRepository extends JpaRepository<SolicitudCliente, Long> {

    List<SolicitudCliente> findByEstado(EstadoSolicitud estado);

    List<SolicitudCliente> findByUsuarioId(Long usuarioId);

    List<SolicitudCliente> findByEstadoOrderByFechaSolicitudAsc(
            EstadoSolicitud estado
    );

}
