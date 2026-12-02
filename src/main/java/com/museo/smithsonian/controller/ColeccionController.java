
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
import jakarta.validation.Valid;

import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;

import com.museo.smithsonian.entity.Usuario;
import com.museo.smithsonian.entity.Coleccion;
import com.museo.smithsonian.dto.ColeccionDTO;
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

    // Mostrar colecciones
    @GetMapping("/empleado/colecciones")
    public String listarColecciones(Model model) {

        model.addAttribute("colecciones", coleccionService.listarTodas());
        model.addAttribute("coleccionDTO", new ColeccionDTO());

        return "empleado/colecciones";
    }

    // Registrar colección
    @PostMapping("/empleado/colecciones")
    public String registrarColeccion(
            @Valid @ModelAttribute("coleccionDTO") ColeccionDTO dto,
            BindingResult result,
            HttpServletRequest request,
            RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute(
                    "error", "Revise los datos de la colección.");
            return "redirect:/empleado/colecciones";
        }

        try {
            Usuario usuario = obtenerUsuarioAutenticado();

            Coleccion coleccion = mapearColeccion(dto);

            coleccionService.registrarColeccion(
                    coleccion, usuario, request.getRemoteAddr());

            redirectAttributes.addFlashAttribute(
                    "mensaje", "Colección registrada correctamente.");

        } catch (IllegalArgumentException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/empleado/colecciones";
    }

    // Actualizar colección
    @PostMapping("/empleado/colecciones/{id}/editar")
    public String actualizarColeccion(
            @PathVariable Long id,
            @Valid @ModelAttribute("coleccionDTO") ColeccionDTO dto,
            BindingResult result,
            HttpServletRequest request,
            RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute(
                    "error", "Revise los datos de la colección.");
            return "redirect:/empleado/colecciones";
        }

        try {
            Usuario usuario = obtenerUsuarioAutenticado();

            Coleccion coleccion = mapearColeccion(dto);

            coleccionService.actualizarColeccion(
                    id, coleccion, usuario, request.getRemoteAddr());

            redirectAttributes.addFlashAttribute(
                    "mensaje", "Colección actualizada correctamente.");

        } catch (IllegalArgumentException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/empleado/colecciones";
    }

    // Desactivar colección
    @PostMapping("/empleado/colecciones/{id}/desactivar")
    public String desactivarColeccion(
            @PathVariable Long id,
            HttpServletRequest request,
            RedirectAttributes redirectAttributes) {

        try {
            Usuario usuario = obtenerUsuarioAutenticado();

            coleccionService.desactivarColeccion(
                    id, usuario, request.getRemoteAddr());

            redirectAttributes.addFlashAttribute(
                    "mensaje", "Colección desactivada correctamente.");

        } catch (IllegalArgumentException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/empleado/colecciones";
    }

    // Activar colección
    @PostMapping("/empleado/colecciones/{id}/activar")
    public String activarColeccion(
            @PathVariable Long id,
            HttpServletRequest request,
            RedirectAttributes redirectAttributes) {

        try {
            Usuario usuario = obtenerUsuarioAutenticado();

            coleccionService.activarColeccion(
                    id, usuario, request.getRemoteAddr());

            redirectAttributes.addFlashAttribute(
                    "mensaje", "Colección activada correctamente.");

        } catch (IllegalArgumentException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/empleado/colecciones";
    }

    // Obtener empleado autenticado
    private Usuario obtenerUsuarioAutenticado() {

        Authentication auth =
                SecurityContextHolder.getContext().getAuthentication();

        if (auth == null || !auth.isAuthenticated()
                || "anonymousUser".equals(auth.getPrincipal())) {
            throw new IllegalStateException(
                    "No existe un usuario autenticado.");
        }

        return usuarioRepository.findByCorreo(auth.getName())
                .orElseThrow(() ->
                        new IllegalArgumentException("Usuario no encontrado."));
    }

    // Convertir DTO en entidad
    private Coleccion mapearColeccion(ColeccionDTO dto) {

        Coleccion coleccion = new Coleccion();

        coleccion.setNombre(dto.getNombre());
        coleccion.setDescripcion(dto.getDescripcion());
        coleccion.setCategoria(dto.getCategoria());
        coleccion.setImagenUrl(dto.getImagenUrl());

        return coleccion;
    }
}
