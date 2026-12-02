
package com.museo.smithsonian.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.museo.smithsonian.entity.Usuario;
import com.museo.smithsonian.repository.UsuarioRepository;

@Service
@Transactional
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

    public void cambiarPassword(
            String correo,
            String passwordActual,
            String passwordNueva,
            String confirmarPassword,
            String ipCliente) {

        Usuario usuario = usuarioRepository.findByCorreo(correo)
            .orElseThrow(() -> new IllegalArgumentException(
                "No se encontró el usuario."
            ));

        if (!passwordEncoder.matches(
                passwordActual,
                usuario.getPassword())) {

            throw new IllegalArgumentException(
                "La contraseña actual es incorrecta."
            );
        }

        if (!passwordNueva.equals(confirmarPassword)) {
            throw new IllegalArgumentException(
                "Las nuevas contraseñas no coinciden."
            );
        }

        if (passwordEncoder.matches(
                passwordNueva,
                usuario.getPassword())) {

            throw new IllegalArgumentException(
                "La nueva contraseña debe ser diferente a la actual."
            );
        }

        usuario.setPassword(passwordEncoder.encode(passwordNueva));
        usuarioRepository.save(usuario);

        bitacoraService.registrarAccion(
            "CAMBIO_PASSWORD",
            "El usuario cambió su contraseña.",
            ipCliente,
            usuario
        );
    }
}
