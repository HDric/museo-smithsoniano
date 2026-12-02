
package com.museo.smithsonian.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

import com.museo.smithsonian.dto.ExposicionDTO;
import com.museo.smithsonian.entity.Exposicion;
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

    // Obtener el empleado autenticado
    private Usuario obtenerUsuarioAutenticado() {

        Authentication auth =
                SecurityContextHolder.getContext().getAuthentication();

        if (auth == null || !auth.isAuthenticated()
                || "anonymousUser".equals(auth.getPrincipal())) {

            throw new IllegalArgumentException(
                    "No existe un empleado autenticado.");
        }

        return usuarioRepository.findByCorreo(auth.getName())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Usuario no encontrado."));
    }

    // Mostrar todas las exposiciones
    @GetMapping("/empleado/exposiciones")
    public String listarExposiciones(Model model) {

        model.addAttribute(
                "exposiciones",
                exposicionService.listarTodas()
        );

        model.addAttribute(
                "exposicionDTO",
                new ExposicionDTO()
        );

        return "empleado/exposiciones";
    }

    // Registrar una exposición
    @PostMapping("/empleado/exposiciones")
    public String registrarExposicion(
            @Valid @ModelAttribute("exposicionDTO") ExposicionDTO dto,
            BindingResult result,
            HttpServletRequest request,
            RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "Revise los datos de la exposición."
            );

            return "redirect:/empleado/exposiciones";
        }

        try {

            Usuario usuario = obtenerUsuarioAutenticado();

            Exposicion exposicion = mapearExposicion(dto);

            exposicionService.registrarExposicion(
                    exposicion,
                    usuario,
                    request.getRemoteAddr()
            );

            redirectAttributes.addFlashAttribute(
                    "mensaje",
                    "Exposición registrada correctamente."
            );

        } catch (IllegalArgumentException | IllegalStateException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "redirect:/empleado/exposiciones";
    }

    // Actualizar una exposición
    @PostMapping("/empleado/exposiciones/{id}/editar")
    public String actualizarExposicion(
            @PathVariable Long id,
            @Valid @ModelAttribute("exposicionDTO") ExposicionDTO dto,
            BindingResult result,
            HttpServletRequest request,
            RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "Revise los datos de la exposición."
            );

            return "redirect:/empleado/exposiciones";
        }

        try {

            Usuario usuario = obtenerUsuarioAutenticado();

            Exposicion exposicion = mapearExposicion(dto);

            exposicionService.actualizarExposicion(
                    id,
                    exposicion,
                    usuario,
                    request.getRemoteAddr()
            );

            redirectAttributes.addFlashAttribute(
                    "mensaje",
                    "Exposición actualizada correctamente."
            );

        } catch (IllegalArgumentException | IllegalStateException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "redirect:/empleado/exposiciones";
    }

    // Convertir DTO en entidad Exposicion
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

            Usuario usuario = obtenerUsuarioAutenticado();

            exposicionService.desactivarExposicion(
                    id,
                    usuario,
                    request.getRemoteAddr()
            );

            redirectAttributes.addFlashAttribute(
                    "mensaje",
                    "Exposición desactivada correctamente."
            );

        } catch (IllegalArgumentException | IllegalStateException e) {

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

            Usuario usuario = obtenerUsuarioAutenticado();

            exposicionService.activarExposicion(
                    id,
                    usuario,
                    request.getRemoteAddr()
            );

            redirectAttributes.addFlashAttribute(
                    "mensaje",
                    "Exposición activada correctamente."
            );

        } catch (IllegalArgumentException | IllegalStateException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "redirect:/empleado/exposiciones";
    }
}
