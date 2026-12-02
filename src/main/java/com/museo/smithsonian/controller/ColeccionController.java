package com.museo.smithsonian.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import jakarta.servlet.http.HttpServletRequest;

import com.museo.smithsonian.entity.Usuario;
import com.museo.smithsonian.repository.UsuarioRepository;
import com.museo.smithsonian.service.ColeccionService;

@Controller
public class ColeccionController {

    private final ColeccionService coleccionService;
    private final UsuarioRepository usuarioRepository;

    public ColeccionController(
            ColeccionService coleccionService,
            UsuarioRepository usuarioRepository) {

        this.coleccionService = coleccionService;
        this.usuarioRepository = usuarioRepository;
    }

    // Mostrar colecciones activas
    @GetMapping("/empleado/colecciones")
    public String listarColecciones(Model model) {

        model.addAttribute(
                "colecciones",
                coleccionService.listarColeccionesActivas()
        );

        return "empleado/colecciones";
    }

    // Desactivar una colección
    @PostMapping("/empleado/colecciones/{id}/desactivar")
    public String desactivarColeccion(
            @PathVariable Long id,
            HttpServletRequest request,
            RedirectAttributes redirectAttributes) {

        try {
            Authentication auth =
                    SecurityContextHolder.getContext().getAuthentication();

            Usuario usuario = usuarioRepository.findByCorreo(auth.getName())
                    .orElseThrow(() ->
                            new IllegalArgumentException("Usuario no encontrado."));

            coleccionService.desactivarColeccion(
                    id,
                    usuario,
                    request.getRemoteAddr()
            );

            redirectAttributes.addFlashAttribute(
                    "mensaje",
                    "Colección desactivada correctamente."
            );

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "redirect:/empleado/colecciones";
    }

    // Activar una colección
    @PostMapping("/empleado/colecciones/{id}/activar")
    public String activarColeccion(
            @PathVariable Long id,
            HttpServletRequest request,
            RedirectAttributes redirectAttributes) {

        try {
            Authentication auth =
                    SecurityContextHolder.getContext().getAuthentication();

            Usuario usuario = usuarioRepository.findByCorreo(auth.getName())
                    .orElseThrow(() ->
                            new IllegalArgumentException("Usuario no encontrado."));

            coleccionService.activarColeccion(
                    id,
                    usuario,
                    request.getRemoteAddr()
            );

            redirectAttributes.addFlashAttribute(
                    "mensaje",
                    "Colección activada correctamente."
            );

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "redirect:/empleado/colecciones";
    }
}
