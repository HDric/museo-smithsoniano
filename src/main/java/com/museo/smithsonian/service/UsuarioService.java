
package com.museo.smithsonian.service;

import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.museo.smithsonian.entity.Usuario;
import com.museo.smithsonian.repository.UsuarioRepository;

@Service
@Transactional
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final BitacoraService bitacoraService;

    public UsuarioService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            BitacoraService bitacoraService) {

        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.bitacoraService = bitacoraService;
    }

    // Registrar un usuario
    public Usuario registrarUsuario(
            Usuario usuario,
            String ipCliente) {

        if (usuarioRepository.existsByCorreo(usuario.getCorreo())) {
            throw new IllegalArgumentException(
                "El correo electrónico ya se encuentra registrado."
            );
        }

        usuario.setPassword(
            passwordEncoder.encode(usuario.getPassword())
        );

        Usuario usuarioGuardado = usuarioRepository.save(usuario);

        bitacoraService.registrarAccion(
            "REGISTRO_USUARIO",
            "Se registró el usuario: " + usuarioGuardado.getCorreo(),
            ipCliente,
            usuarioGuardado
        );

        return usuarioGuardado;
    }

    // Consultar todos los usuarios
    @Transactional(readOnly = true)
    public List<Usuario> listarUsuarios() {
        return usuarioRepository.findAll();
    }

    // Buscar usuario por ID
    @Transactional(readOnly = true)
    public Usuario buscarPorId(Long id) {
        return usuarioRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException(
                "No se encontró el usuario solicitado."
            ));
    }

    // Buscar usuario por correo
    @Transactional(readOnly = true)
    public Usuario buscarPorCorreo(String correo) {
        return usuarioRepository.findByCorreo(correo)
            .orElseThrow(() -> new IllegalArgumentException(
                "No existe un usuario con ese correo."
            ));
    }

    // Bloquear un usuario
    public Usuario bloquearUsuario(
            Long id,
            Usuario administrador,
            String ipCliente) {

        Usuario usuario = buscarPorId(id);
        usuario.setBloqueado(true);

        Usuario usuarioActualizado = usuarioRepository.save(usuario);

        bitacoraService.registrarAccion(
            "BLOQUEO_USUARIO",
            "El administrador bloqueó la cuenta: "
                    + usuario.getCorreo(),
            ipCliente,
            administrador
        );

        return usuarioActualizado;
    }

    // Desbloquear un usuario
    public Usuario desbloquearUsuario(
            Long id,
            Usuario administrador,
            String ipCliente) {

        Usuario usuario = buscarPorId(id);
        usuario.setBloqueado(false);

        Usuario usuarioActualizado = usuarioRepository.save(usuario);

        bitacoraService.registrarAccion(
            "DESBLOQUEO_USUARIO",
            "El administrador desbloqueó la cuenta: "
                    + usuario.getCorreo(),
            ipCliente,
            administrador
        );

        return usuarioActualizado;
    }

    // Consultar usuarios no bloqueados
    @Transactional(readOnly = true)
    public List<Usuario> listarUsuariosNoBloqueados() {
        return usuarioRepository.findByBloqueadoFalse();
    }

}
