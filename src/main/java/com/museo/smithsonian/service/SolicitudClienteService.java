
package com.museo.smithsonian.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.museo.smithsonian.entity.SolicitudCliente;
import com.museo.smithsonian.entity.Usuario;
import com.museo.smithsonian.enums.EstadoSolicitud;
import com.museo.smithsonian.repository.SolicitudClienteRepository;

@Service
@Transactional
public class SolicitudClienteService {

    private final SolicitudClienteRepository solicitudRepository;
    private final BitacoraService bitacoraService;

    public SolicitudClienteService(
            SolicitudClienteRepository solicitudRepository,
            BitacoraService bitacoraService) {

        this.solicitudRepository = solicitudRepository;
        this.bitacoraService = bitacoraService;
    }

    // Registrar una solicitud de cliente
    public SolicitudCliente registrarSolicitud(
            SolicitudCliente solicitud,
            Usuario usuario,
            String ipCliente) {

        if (usuario == null) {
            throw new IllegalArgumentException(
                    "El usuario es obligatorio.");
        }

        if (solicitud == null ||
                solicitud.getObservaciones() == null ||
                solicitud.getObservaciones().isBlank()) {

            throw new IllegalArgumentException(
                    "La descripción de la solicitud es obligatoria.");
        }

        if (solicitud.getObservaciones().length() > 1000) {
            throw new IllegalArgumentException(
                    "La solicitud no puede superar los 1000 caracteres.");
        }

        if (solicitud.getObservaciones().trim().length() < 10) {
            throw new IllegalArgumentException(
                    "La solicitud debe contener al menos 10 caracteres.");
        }

        solicitud.setUsuario(usuario);
        solicitud.setEstado(EstadoSolicitud.PENDIENTE);
        solicitud.setFechaSolicitud(LocalDateTime.now());

        SolicitudCliente guardada =
                solicitudRepository.save(solicitud);

        bitacoraService.registrarAccion(
                "REGISTRO_SOLICITUD",
                "El cliente registró la solicitud con ID: "
                        + guardada.getId(),
                ipCliente,
                usuario
        );

        return guardada;
    }

    // Aprobar una solicitud
    public SolicitudCliente aprobarSolicitud(
            Long id,
            Usuario administrador,
            String ipCliente) {

        if (administrador == null) {
            throw new IllegalArgumentException(
                    "El administrador es obligatorio.");
        }

        SolicitudCliente solicitud = obtenerSolicitudPendiente(id);

        solicitud.setEstado(EstadoSolicitud.APROBADA);
        solicitud.setFechaRevision(LocalDateTime.now());
        solicitud.setRevisadoPor(administrador);

        SolicitudCliente actualizada =
                solicitudRepository.save(solicitud);

        bitacoraService.registrarAccion(
                "APROBACION_SOLICITUD",
                "El administrador aprobó la solicitud con ID: " + id,
                ipCliente,
                administrador
        );

        return actualizada;
    }

    // Rechazar una solicitud
    public SolicitudCliente rechazarSolicitud(
            Long id,
            Usuario administrador,
            String ipCliente) {

        if (administrador == null) {
            throw new IllegalArgumentException(
                    "El administrador es obligatorio.");
        }

        SolicitudCliente solicitud = obtenerSolicitudPendiente(id);

        solicitud.setEstado(EstadoSolicitud.RECHAZADA);
        solicitud.setFechaRevision(LocalDateTime.now());
        solicitud.setRevisadoPor(administrador);

        SolicitudCliente actualizada =
                solicitudRepository.save(solicitud);

        bitacoraService.registrarAccion(
                "RECHAZO_SOLICITUD",
                "El administrador rechazó la solicitud con ID: " + id,
                ipCliente,
                administrador
        );

        return actualizada;
    }

    // Obtener una solicitud que todavía está pendiente
    private SolicitudCliente obtenerSolicitudPendiente(Long id) {

        SolicitudCliente solicitud = solicitudRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Solicitud no encontrada."));

        if (solicitud.getEstado() != EstadoSolicitud.PENDIENTE) {
            throw new IllegalStateException(
                    "La solicitud ya fue revisada anteriormente.");
        }

        return solicitud;
    }

    // Listar todas las solicitudes
    @Transactional(readOnly = true)
    public List<SolicitudCliente> listarSolicitudes() {
        return solicitudRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Page<SolicitudCliente> listarSolicitudes(Pageable pageable) {
        return solicitudRepository.findAll(pageable);
    }

    // Listar solicitudes pendientes
    @Transactional(readOnly = true)
    public List<SolicitudCliente> listarPendientes() {
        return solicitudRepository.findByEstadoOrderByFechaSolicitudAsc(
                EstadoSolicitud.PENDIENTE);
    }

    @Transactional(readOnly = true)
    public Page<SolicitudCliente> listarPendientes(Pageable pageable) {
        return solicitudRepository.findByEstado(
                EstadoSolicitud.PENDIENTE,
                pageable);
    }

    // Consultar solicitudes de un cliente
    @Transactional(readOnly = true)
    public List<SolicitudCliente> listarPorUsuario(Long usuarioId) {
        return solicitudRepository.findByUsuarioId(usuarioId);
    }

    // Consultar solicitudes por estado
    @Transactional(readOnly = true)
    public List<SolicitudCliente> listarPorEstado(
            EstadoSolicitud estado) {
        return solicitudRepository.findByEstado(estado);
    }
}
