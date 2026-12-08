
package com.museo.smithsonian.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import jakarta.servlet.http.HttpServletRequest;

import com.museo.smithsonian.entity.Rol;
import com.museo.smithsonian.entity.Usuario;
import com.museo.smithsonian.enums.RolNombre;
import com.museo.smithsonian.repository.RolRepository;
import com.museo.smithsonian.repository.UsuarioRepository;
import com.museo.smithsonian.service.UsuarioService;
import com.museo.smithsonian.util.ClienteIpResolver;

@Controller
public class AdminUsuarioController {

    private final UsuarioService usuarioService;
    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;

    public AdminUsuarioController(
            UsuarioService usuarioService,
            UsuarioRepository usuarioRepository,
            RolRepository rolRepository) {

        this.usuarioService = usuarioService;
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
    }

    // Obtener el administrador autenticado
    private Usuario obtenerAdministrador() {

        Authentication auth =
                SecurityContextHolder.getContext().getAuthentication();

        if (auth == null || !auth.isAuthenticated()) {
            throw new IllegalArgumentException(
                    "No existe un administrador autenticado.");
        }

        return usuarioRepository.findByCorreo(auth.getName())
                .orElseThrow(() -> new IllegalArgumentException(
                        "No se encontró el administrador."));
    }

    // Listar usuarios
    @GetMapping("/admin/usuarios")
    public String listarUsuarios(Model model) {

        model.addAttribute(
                "usuarios",
                usuarioService.listarUsuarios()
        );

        return "admin/usuarios";
    }

    @PostMapping("/admin/usuarios")
    public String crearUsuario(
            @RequestParam String nombres,
            @RequestParam String apellidos,
            @RequestParam String correo,
            @RequestParam String password,
            @RequestParam RolNombre rol,
            HttpServletRequest request,
            RedirectAttributes redirectAttributes) {

        try {
            Usuario administrador = obtenerAdministrador();
            Rol rolSeleccionado = rolRepository.findByNombre(rol)
                    .orElseThrow(() -> new IllegalArgumentException("El rol seleccionado no existe."));

            usuarioService.crearUsuario(
                    nombres,
                    apellidos,
                    correo.trim(),
                    password,
                    rolSeleccionado,
                    administrador,
                    ClienteIpResolver.resolver(request)
            );

            redirectAttributes.addFlashAttribute("mensaje", "Usuario creado correctamente.");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/admin/usuarios";
    }

    @PostMapping("/admin/usuarios/{id}/editar")
    public String editarUsuario(
            @PathVariable Long id,
            @RequestParam String nombres,
            @RequestParam String apellidos,
            @RequestParam String correo,
            HttpServletRequest request,
            RedirectAttributes redirectAttributes) {

        try {
            Usuario administrador = obtenerAdministrador();
            usuarioService.actualizarUsuario(
                    id,
                    nombres,
                    apellidos,
                    correo.trim(),
                    administrador,
                    ClienteIpResolver.resolver(request)
            );

            redirectAttributes.addFlashAttribute("mensaje", "Usuario actualizado correctamente.");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/admin/usuarios";
    }

    // Bloquear usuario
    @PostMapping("/admin/usuarios/{id}/bloquear")
    public String bloquearUsuario(
            @PathVariable Long id,
            HttpServletRequest request,
            RedirectAttributes redirectAttributes) {

        try {

            Usuario administrador = obtenerAdministrador();

            // Evitar que el administrador se bloquee a sí mismo
            if (administrador.getId().equals(id)) {
                throw new IllegalArgumentException(
                        "No puedes bloquear tu propia cuenta.");
            }

            usuarioService.bloquearUsuario(
                    id,
                    administrador,
                    ClienteIpResolver.resolver(request)
            );

            redirectAttributes.addFlashAttribute(
                    "mensaje",
                    "Usuario bloqueado correctamente."
            );

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "redirect:/admin/usuarios";
    }

    // Desbloquear usuario
    @PostMapping("/admin/usuarios/{id}/desbloquear")
    public String desbloquearUsuario(
            @PathVariable Long id,
            HttpServletRequest request,
            RedirectAttributes redirectAttributes) {

        try {

            Usuario administrador = obtenerAdministrador();

            usuarioService.desbloquearUsuario(
                    id,
                    administrador,
                    ClienteIpResolver.resolver(request)
            );

            redirectAttributes.addFlashAttribute(
                    "mensaje",
                    "Usuario desbloqueado correctamente."
            );

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "redirect:/admin/usuarios";
    }
}
