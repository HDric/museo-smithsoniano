
package com.museo.smithsonian.service;

import java.util.List;
import java.util.regex.Pattern;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.museo.smithsonian.entity.Usuario;
import com.museo.smithsonian.repository.UsuarioRepository;
import com.museo.smithsonian.entity.Rol;


@Service
@Transactional
public class UsuarioService {

    private static final Pattern PASSWORD_PATTERN = Pattern.compile("^(?=.*[A-Za-z])(?=.*\\d).{8,}$");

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

    public Usuario crearUsuario(
            String nombres,
            String apellidos,
            String correo,
            String password,
            Rol rol,
            Usuario administrador,
            String ipCliente) {

        if (nombres == null || nombres.isBlank() || nombres.length() > 100
                || apellidos == null || apellidos.isBlank() || apellidos.length() > 100) {
            throw new IllegalArgumentException("Los nombres y apellidos son obligatorios y no pueden superar 100 caracteres.");
        }
        if (correo == null || correo.isBlank() || correo.length() > 150) {
            throw new IllegalArgumentException("El correo es obligatorio y no puede superar 150 caracteres.");
        }
        if (password == null || !PASSWORD_PATTERN.matcher(password).matches()) {
            throw new IllegalArgumentException("La contraseña debe tener al menos 8 caracteres, incluyendo letras y números.");
        }
        if (usuarioRepository.existsByCorreo(correo)) {
            throw new IllegalArgumentException("El correo electrónico ya se encuentra registrado.");
        }

        Usuario usuario = new Usuario();
        usuario.setNombres(nombres);
        usuario.setApellidos(apellidos);
        usuario.setCorreo(correo);
        usuario.setPassword(passwordEncoder.encode(password));
        usuario.setRol(rol);
        usuario.setActivo(true);
        usuario.setBloqueado(false);
        Usuario guardado = usuarioRepository.save(usuario);

        bitacoraService.registrarAccion(
                "CREACION_USUARIO",
                "El administrador creó la cuenta: " + correo,
                ipCliente,
                administrador
        );
        return guardado;
    }

    public Usuario actualizarUsuario(
            Long id,
            String nombres,
            String apellidos,
            String correo,
            Usuario administrador,
            String ipCliente) {

        Usuario usuario = buscarPorId(id);
        if (nombres == null || nombres.isBlank() || nombres.length() > 100) {
            throw new IllegalArgumentException("Los nombres son obligatorios y no pueden superar 100 caracteres.");
        }
        if (apellidos == null || apellidos.isBlank() || apellidos.length() > 100) {
            throw new IllegalArgumentException("Los apellidos son obligatorios y no pueden superar 100 caracteres.");
        }
        if (correo == null || correo.isBlank() || correo.length() > 150) {
            throw new IllegalArgumentException("El correo es obligatorio y no puede superar 150 caracteres.");
        }
        if (!correo.equals(usuario.getCorreo()) && usuarioRepository.existsByCorreo(correo)) {
            throw new IllegalArgumentException("El correo electrónico ya se encuentra registrado.");
        }

        usuario.setNombres(nombres);
        usuario.setApellidos(apellidos);
        usuario.setCorreo(correo);
        Usuario actualizado = usuarioRepository.save(usuario);

        bitacoraService.registrarAccion(
                "ACTUALIZACION_USUARIO",
                "El administrador actualizó la cuenta: " + correo,
                ipCliente,
                administrador
        );
        return actualizado;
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
