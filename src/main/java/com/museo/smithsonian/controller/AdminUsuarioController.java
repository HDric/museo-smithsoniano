package com.museo.smithsonian.controller;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpServletRequest;

import com.museo.smithsonian.entity.Usuario;
import com.museo.smithsonian.service.UsuarioService;
import com.museo.smithsonian.repository.RolRepository;
import com.museo.smithsonian.enums.RolNombre;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AdminUsuarioController {

    private final UsuarioService usuarioService;
    private final RolRepository rolRepository;

    public AdminUsuarioController(UsuarioService usuarioService, RolRepository rolRepository) {
        this.usuarioService = usuarioService;
        this.rolRepository = rolRepository;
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

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Usuario administrador = usuarioService.buscarPorCorreo(auth.getName());
        try {
            com.museo.smithsonian.entity.Rol rolEntidad = rolRepository.findByNombre(rol)
                    .orElseThrow(() -> new IllegalArgumentException("Rol no encontrado."));
            usuarioService.crearUsuario(nombres, apellidos, correo, password, rolEntidad,
                    administrador, request.getRemoteAddr());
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

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Usuario administrador = usuarioService.buscarPorCorreo(auth.getName());
        try {
            usuarioService.actualizarUsuario(id, nombres, apellidos, correo,
                    administrador, request.getRemoteAddr());
            redirectAttributes.addFlashAttribute("mensaje", "Usuario actualizado correctamente.");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/usuarios";
    }

    // Mostrar todos los usuarios registrados
    @GetMapping("/admin/usuarios")
    public String listarUsuarios(Model model) {

        model.addAttribute(
                "usuarios",
                usuarioService.listarUsuarios()
        );

        return "admin/usuarios";
    }

    // Bloquear un usuario
    @PostMapping("/admin/usuarios/{id}/bloquear")
    public String bloquearUsuario(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes,
            HttpServletRequest request) {

        try {

            // Obtener el administrador autenticado
            Authentication authentication =
                    SecurityContextHolder.getContext().getAuthentication();

            Usuario administrador = usuarioService.buscarPorCorreo(
                    authentication.getName()
            );

            // Bloquear usuario y registrar la acción
            usuarioService.bloquearUsuario(
                    id,
                    administrador,
                    request.getRemoteAddr()
            );

            redirectAttributes.addFlashAttribute(
                    "mensaje",
                    "El usuario fue bloqueado correctamente."
            );

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "redirect:/admin/usuarios";
    }

    // Desbloquear un usuario
    @PostMapping("/admin/usuarios/{id}/desbloquear")
    public String desbloquearUsuario(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes,
            HttpServletRequest request) {

        try {

            // Obtener el administrador autenticado
            Authentication authentication =
                    SecurityContextHolder.getContext().getAuthentication();

            Usuario administrador = usuarioService.buscarPorCorreo(
                    authentication.getName()
            );

            // Desbloquear usuario y registrar la acción
            usuarioService.desbloquearUsuario(
                    id,
                    administrador,
                    request.getRemoteAddr()
            );

            redirectAttributes.addFlashAttribute(
                    "mensaje",
                    "El usuario fue desbloqueado correctamente."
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
