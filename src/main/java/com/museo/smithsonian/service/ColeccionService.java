package com.museo.smithsonian.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.museo.smithsonian.entity.Coleccion;
import com.museo.smithsonian.entity.Usuario;
import com.museo.smithsonian.repository.ColeccionRepository;

@Service
@Transactional
public class ColeccionService {

    private final ColeccionRepository coleccionRepository;
    private final BitacoraService bitacoraService;

    public ColeccionService(
            ColeccionRepository coleccionRepository,
            BitacoraService bitacoraService) {

        this.coleccionRepository = coleccionRepository;
        this.bitacoraService = bitacoraService;
    }

    // Registrar una colección
    public Coleccion registrarColeccion(
            Coleccion coleccion,
            Usuario usuario,
            String ipCliente) {

        validarColeccion(coleccion);

        coleccion.setActiva(true);

        Coleccion guardada = coleccionRepository.save(coleccion);

        bitacoraService.registrarAccion(
                "REGISTRO_COLECCION",
                "Se registró la colección: " + guardada.getNombre(),
                ipCliente,
                usuario
        );

        return guardada;
    }

    // Actualizar una colección
    public Coleccion actualizarColeccion(
            Long id,
            Coleccion datos,
            Usuario usuario,
            String ipCliente) {

        validarColeccion(datos);

        Coleccion coleccion = buscarPorId(id);

        coleccion.setNombre(datos.getNombre());
        coleccion.setDescripcion(datos.getDescripcion());
        coleccion.setCategoria(datos.getCategoria());
        coleccion.setImagenUrl(datos.getImagenUrl());

        Coleccion actualizada = coleccionRepository.save(coleccion);

        bitacoraService.registrarAccion(
                "ACTUALIZACION_COLECCION",
                "Se actualizó la colección: " + actualizada.getNombre(),
                ipCliente,
                usuario
        );

        return actualizada;
    }

    // Desactivar una colección
    public void desactivarColeccion(
            Long id,
            Usuario usuario,
            String ipCliente) {

        Coleccion coleccion = buscarPorId(id);

        coleccion.setActiva(false);

        coleccionRepository.save(coleccion);

        bitacoraService.registrarAccion(
                "DESACTIVACION_COLECCION",
                "Se desactivó la colección: " + coleccion.getNombre(),
                ipCliente,
                usuario
        );
    }

    // Activar una colección
    public void activarColeccion(
            Long id,
            Usuario usuario,
            String ipCliente) {

        Coleccion coleccion = buscarPorId(id);

        coleccion.setActiva(true);

        coleccionRepository.save(coleccion);

        bitacoraService.registrarAccion(
                "ACTIVACION_COLECCION",
                "Se activó la colección: " + coleccion.getNombre(),
                ipCliente,
                usuario
        );
    }

    // Listar colecciones activas
    @Transactional(readOnly = true)
    public List<Coleccion> listarColeccionesActivas() {
        return coleccionRepository.findByActivaTrue();
    }

    @Transactional(readOnly = true)
    public Optional<Coleccion> buscarActivaPorId(Long id) {
        return coleccionRepository.findByIdAndActivaTrue(id);
    }

    // Listar todas las colecciones
    @Transactional(readOnly = true)
    public List<Coleccion> listarTodas() {
        return coleccionRepository.findAll();
    }

    // Buscar colecciones por nombre
    @Transactional(readOnly = true)
    public List<Coleccion> buscarPorNombre(String nombre) {
        return coleccionRepository.findByNombreContainingIgnoreCase(nombre);
    }

    // Buscar colecciones por categoría
    @Transactional(readOnly = true)
    public List<Coleccion> buscarPorCategoria(String categoria) {
        return coleccionRepository.findByCategoriaIgnoreCase(categoria);
    }

    // Buscar una colección por ID
    @Transactional(readOnly = true)
    public Coleccion buscarPorId(Long id) {
        return coleccionRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Colección no encontrada."));
    }

    // Validar los datos de la colección
    private void validarColeccion(Coleccion coleccion) {

        if (coleccion == null) {
            throw new IllegalArgumentException("La colección es obligatoria.");
        }

        if (coleccion.getNombre() == null ||
                coleccion.getNombre().isBlank()) {
            throw new IllegalArgumentException("El nombre es obligatorio.");
        }

        if (coleccion.getDescripcion() == null ||
                coleccion.getDescripcion().isBlank()) {
            throw new IllegalArgumentException("La descripción es obligatoria.");
        }

        if (coleccion.getCategoria() == null ||
                coleccion.getCategoria().isBlank()) {
            throw new IllegalArgumentException("La categoría es obligatoria.");
        }
    }
}
