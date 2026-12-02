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
import com.museo.smithsonian.dto.ExposicionDTO;
import com.museo.smithsonian.entity.Exposicion;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import jakarta.validation.Valid;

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
        model.addAttribute("exposicionDTO", new ExposicionDTO());

        return "empleado/exposiciones";
    }

    @PostMapping("/empleado/exposiciones")
    public String registrarExposicion(
            @Valid @ModelAttribute("exposicionDTO") ExposicionDTO dto,
            BindingResult result,
            HttpServletRequest request,
            RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("error", "Revise los datos de la exposición.");
            return "redirect:/empleado/exposiciones";
        }

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Usuario usuario = usuarioRepository.findByCorreo(auth.getName())
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado."));

        Exposicion exposicion = mapearExposicion(dto);
        exposicionService.registrarExposicion(exposicion, usuario, request.getRemoteAddr());
        redirectAttributes.addFlashAttribute("mensaje", "Exposición registrada correctamente.");
        return "redirect:/empleado/exposiciones";
    }

    @PostMapping("/empleado/exposiciones/{id}/editar")
    public String actualizarExposicion(
            @PathVariable Long id,
            @Valid @ModelAttribute("exposicionDTO") ExposicionDTO dto,
            BindingResult result,
            HttpServletRequest request,
            RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("error", "Revise los datos de la exposición.");
            return "redirect:/empleado/exposiciones";
        }

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Usuario usuario = usuarioRepository.findByCorreo(auth.getName())
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado."));

        Exposicion exposicion = mapearExposicion(dto);
        exposicionService.actualizarExposicion(id, exposicion, usuario, request.getRemoteAddr());
        redirectAttributes.addFlashAttribute("mensaje", "Exposición actualizada correctamente.");
        return "redirect:/empleado/exposiciones";
    }

    private Exposicion mapearExposicion(ExposicionDTO dto) {
        Exposicion exposicion = new Exposicion();
        exposicion.setTitulo(dto.getTitulo());
        exposicion.setDescripcion(dto.getDescripcion());
        exposicion.setUbicacion(dto.getUbicacion());
        exposicion.setFechaInicio(dto.getFechaInicio());
        exposicion.setFechaFin(dto.getFechaFin());
        exposicion.setImagenUrl(dto.getImagenUrl());
        return exposicion;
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
