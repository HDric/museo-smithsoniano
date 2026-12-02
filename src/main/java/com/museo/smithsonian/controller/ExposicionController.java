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
import com.museo.smithsonian.service.ExposicionService;

@Controller
public class ExposicionController {

    private final ExposicionService exposicionService;
    private final UsuarioRepository usuarioRepository;

    public ExposicionController(
            ExposicionService exposicionService,
            UsuarioRepository usuarioRepository) {

        this.exposicionService = exposicionService;
        this.usuarioRepository = usuarioRepository;
    }

    // Mostrar exposiciones activas
    @GetMapping("/empleado/exposiciones")
    public String listarExposiciones(Model model) {

        model.addAttribute(
                "exposiciones",
                exposicionService.listarExposicionesActivas()
        );

        return "empleado/exposiciones";
    }

    // Desactivar una exposición
    @PostMapping("/empleado/exposiciones/{id}/desactivar")
    public String desactivarExposicion(
            @PathVariable Long id,
            HttpServletRequest request,
            RedirectAttributes redirectAttributes) {

        try {
            Authentication auth =
                    SecurityContextHolder.getContext().getAuthentication();

            Usuario usuario = usuarioRepository.findByCorreo(auth.getName())
                    .orElseThrow(() ->
                            new IllegalArgumentException("Usuario no encontrado."));

            exposicionService.desactivarExposicion(
                    id,
                    usuario,
                    request.getRemoteAddr()
            );

            redirectAttributes.addFlashAttribute(
                    "mensaje",
                    "Exposición desactivada correctamente."
            );

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "redirect:/empleado/exposiciones";
    }

    // Activar una exposición
    @PostMapping("/empleado/exposiciones/{id}/activar")
    public String activarExposicion(
            @PathVariable Long id,
            HttpServletRequest request,
            RedirectAttributes redirectAttributes) {

        try {
            Authentication auth =
                    SecurityContextHolder.getContext().getAuthentication();

            Usuario usuario = usuarioRepository.findByCorreo(auth.getName())
                    .orElseThrow(() ->
                            new IllegalArgumentException("Usuario no encontrado."));

            exposicionService.activarExposicion(
                    id,
                    usuario,
                    request.getRemoteAddr()
            );

            redirectAttributes.addFlashAttribute(
                    "mensaje",
                    "Exposición activada correctamente."
            );

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "redirect:/empleado/exposiciones";
    }
}
