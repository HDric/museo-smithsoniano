package com.museo.smithsonian.service;

import java.util.List;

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

        Bitacora registro = new Bitacora();

        registro.setAccion(accion);
        registro.setDescripcion(descripcion);
        registro.setIpCliente(ipCliente);
        registro.setUsuario(usuario);

        return bitacoraRepository.save(registro);
    }

    // Consultar todos los registros
    @Transactional(readOnly = true)
    public List<Bitacora> listarRegistros() {
        return bitacoraRepository.findAll();
    }

    // Consultar registros de un usuario
    @Transactional(readOnly = true)
    public List<Bitacora> listarPorUsuario(Long usuarioId) {
        return bitacoraRepository.findByUsuarioId(usuarioId);
    }

    // Buscar registros por acción
    @Transactional(readOnly = true)
    public List<Bitacora> buscarPorAccion(String accion) {
        return bitacoraRepository.findByAccionContainingIgnoreCase(accion);
    }
}
