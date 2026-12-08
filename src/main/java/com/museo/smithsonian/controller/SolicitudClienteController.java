package com.museo.smithsonian.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.servlet.http.HttpServletRequest;

import com.museo.smithsonian.entity.Usuario;
import com.museo.smithsonian.repository.UsuarioRepository;
import com.museo.smithsonian.service.SolicitudClienteService;
import com.museo.smithsonian.util.ClienteIpResolver;

@Controller
public class SolicitudClienteController {

    private final SolicitudClienteService solicitudService;
    private final UsuarioRepository usuarioRepository;

    public SolicitudClienteController(
            SolicitudClienteService solicitudService,
            UsuarioRepository usuarioRepository) {

        this.solicitudService = solicitudService;
        this.usuarioRepository = usuarioRepository;
    }

    // Mostrar todas las solicitudes
    @GetMapping("/admin/solicitudes")
    public String listarSolicitudes(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            Model model) {

        Page<com.museo.smithsonian.entity.SolicitudCliente> solicitudes =
                solicitudService.listarSolicitudes(
                        PageRequest.of(Math.max(page, 0), size));
        model.addAttribute("solicitudes", solicitudes);
        model.addAttribute("pagina", solicitudes);

        return "admin/solicitudes";
    }

    // Mostrar solicitudes pendientes
    @GetMapping("/admin/solicitudes/pendientes")
    public String listarPendientes(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            Model model) {

        Page<com.museo.smithsonian.entity.SolicitudCliente> solicitudes =
                solicitudService.listarPendientes(
                        PageRequest.of(Math.max(page, 0), size));
        model.addAttribute("solicitudes", solicitudes);
        model.addAttribute("pagina", solicitudes);
        model.addAttribute("soloPendientes", true);

        return "admin/solicitudes";
    }

    // Aprobar una solicitud
    @PostMapping("/admin/solicitudes/{id}/aprobar")
    public String aprobarSolicitud(
            @PathVariable Long id,
            HttpServletRequest request,
            RedirectAttributes redirectAttributes) {

        try {
            Authentication auth =
                    SecurityContextHolder.getContext().getAuthentication();

            Usuario administrador = usuarioRepository
                    .findByCorreo(auth.getName())
                    .orElseThrow(() ->
                            new IllegalArgumentException("Usuario no encontrado."));

            solicitudService.aprobarSolicitud(
                    id,
                    administrador,
                    ClienteIpResolver.resolver(request)
            );

            redirectAttributes.addFlashAttribute(
                    "mensaje",
                    "La solicitud fue aprobada correctamente."
            );

        } catch (IllegalArgumentException | IllegalStateException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "redirect:/admin/solicitudes";
    }

    // Rechazar una solicitud
    @PostMapping("/admin/solicitudes/{id}/rechazar")
    public String rechazarSolicitud(
            @PathVariable Long id,
            HttpServletRequest request,
            RedirectAttributes redirectAttributes) {

        try {
            Authentication auth =
                    SecurityContextHolder.getContext().getAuthentication();

            Usuario administrador = usuarioRepository
                    .findByCorreo(auth.getName())
                    .orElseThrow(() ->
                            new IllegalArgumentException("Usuario no encontrado."));

            solicitudService.rechazarSolicitud(
                    id,
                    administrador,
                    ClienteIpResolver.resolver(request)
            );

            redirectAttributes.addFlashAttribute(
                    "mensaje",
                    "La solicitud fue rechazada correctamente."
            );

        } catch (IllegalArgumentException | IllegalStateException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "redirect:/admin/solicitudes";
    }
}
