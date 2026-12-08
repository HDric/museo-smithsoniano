package com.museo.smithsonian.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.museo.smithsonian.entity.Exposicion;
import com.museo.smithsonian.entity.Usuario;
import com.museo.smithsonian.repository.ExposicionRepository;

@Service
@Transactional
public class ExposicionService {

    private final ExposicionRepository exposicionRepository;
    private final BitacoraService bitacoraService;

    public ExposicionService(
            ExposicionRepository exposicionRepository,
            BitacoraService bitacoraService) {

        this.exposicionRepository = exposicionRepository;
        this.bitacoraService = bitacoraService;
    }

    // Registrar una exposición
    public Exposicion registrarExposicion(
            Exposicion exposicion,
            Usuario usuario,
            String ipCliente) {

        validarExposicion(exposicion);

        exposicion.setActiva(true);

        Exposicion guardada = exposicionRepository.save(exposicion);

        bitacoraService.registrarAccion(
                "REGISTRO_EXPOSICION",
                "Se registró la exposición: " + guardada.getTitulo(),
                ipCliente,
                usuario
        );

        return guardada;
    }

    // Actualizar una exposición
    public Exposicion actualizarExposicion(
            Long id,
            Exposicion datos,
            Usuario usuario,
            String ipCliente) {

        validarExposicion(datos);

        Exposicion exposicion = exposicionRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Exposición no encontrada."));

        exposicion.setTitulo(datos.getTitulo());
        exposicion.setDescripcion(datos.getDescripcion());
        exposicion.setUbicacion(datos.getUbicacion());
        exposicion.setFechaInicio(datos.getFechaInicio());
        exposicion.setFechaFin(datos.getFechaFin());
        exposicion.setImagenUrl(datos.getImagenUrl());

        Exposicion actualizada = exposicionRepository.save(exposicion);

        bitacoraService.registrarAccion(
                "ACTUALIZACION_EXPOSICION",
                "Se actualizó la exposición: " + actualizada.getTitulo(),
                ipCliente,
                usuario
        );

        return actualizada;
    }

    // Desactivar una exposición
    public void desactivarExposicion(
            Long id,
            Usuario usuario,
            String ipCliente) {

        Exposicion exposicion = buscarPorId(id);

        exposicion.setActiva(false);

        exposicionRepository.save(exposicion);

        bitacoraService.registrarAccion(
                "DESACTIVACION_EXPOSICION",
                "Se desactivó la exposición: " + exposicion.getTitulo(),
                ipCliente,
                usuario
        );
    }

    // Activar nuevamente una exposición
    public void activarExposicion(
            Long id,
            Usuario usuario,
            String ipCliente) {

        Exposicion exposicion = buscarPorId(id);

        exposicion.setActiva(true);

        exposicionRepository.save(exposicion);

        bitacoraService.registrarAccion(
                "ACTIVACION_EXPOSICION",
                "Se activó la exposición: " + exposicion.getTitulo(),
                ipCliente,
                usuario
        );
    }

    // Listar exposiciones activas
    @Transactional(readOnly = true)
    public List<Exposicion> listarExposicionesActivas() {
        return exposicionRepository.findByActivaTrue();
    }

    @Transactional(readOnly = true)
    public Optional<Exposicion> buscarActivaPorId(Long id) {
        return exposicionRepository.findByIdAndActivaTrue(id);
    }

    // Listar todas las exposiciones
    @Transactional(readOnly = true)
    public List<Exposicion> listarTodas() {
        return exposicionRepository.findAll();
    }

    // Buscar exposiciones por título
    @Transactional(readOnly = true)
    public List<Exposicion> buscarPorTitulo(String titulo) {
        return exposicionRepository.findByTituloContainingIgnoreCase(titulo);
    }

    // Buscar una exposición por ID
    @Transactional(readOnly = true)
    public Exposicion buscarPorId(Long id) {
        return exposicionRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Exposición no encontrada."));
    }

    // Validar los datos de la exposición
    private void validarExposicion(Exposicion exposicion) {

        if (exposicion == null) {
            throw new IllegalArgumentException("La exposición es obligatoria.");
        }

        if (exposicion.getTitulo() == null ||
                exposicion.getTitulo().isBlank()) {
            throw new IllegalArgumentException("El título es obligatorio.");
        }

        if (exposicion.getDescripcion() == null ||
                exposicion.getDescripcion().isBlank()) {
            throw new IllegalArgumentException("La descripción es obligatoria.");
        }

        if (exposicion.getUbicacion() == null ||
                exposicion.getUbicacion().isBlank()) {
            throw new IllegalArgumentException("La ubicación es obligatoria.");
        }

        if (exposicion.getFechaInicio() != null &&
                exposicion.getFechaFin() != null &&
                exposicion.getFechaFin().isBefore(exposicion.getFechaInicio())) {
            throw new IllegalArgumentException(
                    "La fecha de finalización no puede ser anterior a la fecha de inicio.");
        }
    }
}
