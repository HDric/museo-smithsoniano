package com.museo.smithsonian.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.museo.smithsonian.dto.CambiarPasswordDTO;
import com.museo.smithsonian.entity.Usuario;
import com.museo.smithsonian.repository.UsuarioRepository;

@Service
public class CambiarPasswordService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final BitacoraService bitacoraService;

    public CambiarPasswordService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            BitacoraService bitacoraService) {

        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.bitacoraService = bitacoraService;
    }

    // Cambiar contraseña y registrar la acción
    @Transactional
    public void cambiarPassword(
            String correo,
            CambiarPasswordDTO dto,
            String ipCliente) {

        Usuario usuario = usuarioRepository.findByCorreo(correo)
                .orElseThrow(() ->
                    new IllegalArgumentException("Usuario no encontrado."));

        // Verificar contraseña actual
        if (!passwordEncoder.matches(
                dto.getPasswordActual(), usuario.getPassword())) {

            throw new IllegalArgumentException(
                    "La contraseña actual es incorrecta.");
        }

        // Verificar que las contraseñas nuevas coincidan
        if (!dto.getPasswordNueva().equals(dto.getConfirmarPassword())) {

            throw new IllegalArgumentException(
                    "Las contraseñas nuevas no coinciden.");
        }

        // Verificar que la nueva contraseña sea diferente
        if (passwordEncoder.matches(
                dto.getPasswordNueva(), usuario.getPassword())) {

            throw new IllegalArgumentException(
                    "La nueva contraseña debe ser diferente a la actual.");
        }

        // Guardar la nueva contraseña cifrada
        usuario.setPassword(
                passwordEncoder.encode(dto.getPasswordNueva()));

        usuarioRepository.save(usuario);

        // Registrar el cambio en la bitácora
        bitacoraService.registrarAccion(
                "CAMBIO_PASSWORD",
                "El usuario cambió su contraseña.",
                ipCliente,
                usuario
        );
    }
    
}
