package com.museo.smithsonian.service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.museo.smithsonian.entity.Bitacora;
import com.museo.smithsonian.entity.Usuario;
import com.museo.smithsonian.repository.BitacoraRepository;

@Service
@Transactional
public class BitacoraService {

    private final BitacoraRepository bitacoraRepository;

    public BitacoraService(BitacoraRepository bitacoraRepository) {
        this.bitacoraRepository = bitacoraRepository;
    }

    // Registrar una acción en la bitácora
    public Bitacora registrarAccion(
            String accion,
            String descripcion,
            String ipCliente,
            Usuario usuario) {

        if (ipCliente == null || ipCliente.isBlank()) {
            throw new IllegalArgumentException(
                    "La dirección IP del cliente es obligatoria para registrar la acción.");
        }

        Bitacora registro = new Bitacora();

        registro.setAccion(accion);
        registro.setDescripcion(descripcion);
        registro.setIpCliente(ipCliente);
        registro.setUsuario(usuario);

        return bitacoraRepository.save(registro);
    }

    // Consultar todos los registros, empezando por los más recientes
    @Transactional(readOnly = true)
    public List<Bitacora> listarRegistros() {
        return bitacoraRepository.findAllByOrderByFechaHoraDescIdDesc();
    }

    @Transactional(readOnly = true)
    public Page<Bitacora> listarRegistros(Pageable pageable) {
        return bitacoraRepository.findAllByOrderByFechaHoraDescIdDesc(pageable);
    }

    // Consultar registros de un usuario
    @Transactional(readOnly = true)
    public List<Bitacora> listarPorUsuario(Long usuarioId) {
        return bitacoraRepository.findByUsuarioId(usuarioId);
    }

    // Buscar registros por acción o por texto de la descripción
    @Transactional(readOnly = true)
    public List<Bitacora> buscarPorAccion(String accion) {
        return bitacoraRepository
                .findByAccionContainingIgnoreCaseOrDescripcionContainingIgnoreCaseOrderByFechaHoraDescIdDesc(
                        accion,
                        accion);
    }

    @Transactional(readOnly = true)
    public Page<Bitacora> buscarPorAccion(String accion, Pageable pageable) {
        return bitacoraRepository
                .findByAccionContainingIgnoreCaseOrDescripcionContainingIgnoreCaseOrderByFechaHoraDescIdDesc(
                        accion,
                        accion,
                        pageable);
    }
}
