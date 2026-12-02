
package com.museo.smithsonian.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

import com.museo.smithsonian.dto.SolicitudClienteDTO;
import com.museo.smithsonian.entity.SolicitudCliente;
import com.museo.smithsonian.entity.Usuario;
import com.museo.smithsonian.repository.UsuarioRepository;
import com.museo.smithsonian.service.SolicitudClienteService;

@Controller
public class ClienteSolicitudController {

    private final SolicitudClienteService solicitudService;
    private final UsuarioRepository usuarioRepository;

    public ClienteSolicitudController(
            SolicitudClienteService solicitudService,
            UsuarioRepository usuarioRepository) {

        this.solicitudService = solicitudService;
        this.usuarioRepository = usuarioRepository;
    }

    // Obtener el usuario autenticado
    private Usuario obtenerUsuarioAutenticado() {

        Authentication auth =
                SecurityContextHolder.getContext().getAuthentication();

        if (auth == null || !auth.isAuthenticated()
                || "anonymousUser".equals(auth.getPrincipal())) {

            throw new IllegalArgumentException(
                    "No existe un usuario autenticado.");
        }

        return usuarioRepository.findByCorreo(auth.getName())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Usuario no encontrado."));
    }

    // Mostrar las solicitudes del cliente
    @GetMapping("/cliente/solicitudes")
    public String listarSolicitudes(Model model) {

        Usuario usuario = obtenerUsuarioAutenticado();

        model.addAttribute(
                "solicitudes",
                solicitudService.listarPorUsuario(usuario.getId())
        );

        return "cliente/solicitudes";
    }

    // Mostrar formulario para registrar una solicitud
    @GetMapping("/cliente/solicitudes/nueva")
    public String mostrarFormulario(Model model) {

        model.addAttribute(
                "solicitud",
                new SolicitudClienteDTO()
        );

        return "cliente/nueva-solicitud";
    }

    // Registrar una nueva solicitud
    @PostMapping("/cliente/solicitudes/registrar")
    public String registrarSolicitud(
            @Valid @ModelAttribute("solicitud") SolicitudClienteDTO dto,
            BindingResult resultado,
            HttpServletRequest request,
            RedirectAttributes redirectAttributes) {

        if (resultado.hasErrors()) {
            return "cliente/nueva-solicitud";
        }

        try {

            Usuario usuario = obtenerUsuarioAutenticado();

            SolicitudCliente solicitud = new SolicitudCliente();
            solicitud.setObservaciones(dto.getObservaciones());

            solicitudService.registrarSolicitud(
                    solicitud,
                    usuario,
                    request.getRemoteAddr()
            );

            redirectAttributes.addFlashAttribute(
                    "mensaje",
                    "Solicitud enviada correctamente."
            );

        } catch (IllegalArgumentException | IllegalStateException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "redirect:/cliente/solicitudes";
    }
}
