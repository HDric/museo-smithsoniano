package com.museo.smithsonian.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import com.museo.smithsonian.entity.Usuario;
import com.museo.smithsonian.repository.UsuarioRepository;
import com.museo.smithsonian.service.CompraService;
import com.museo.smithsonian.service.SolicitudClienteService;

@Controller
public class ClienteController {

    private final UsuarioRepository usuarioRepository;
    private final CompraService compraService;
    private final SolicitudClienteService solicitudService;

    public ClienteController(
            UsuarioRepository usuarioRepository,
            CompraService compraService,
            SolicitudClienteService solicitudService) {

        this.usuarioRepository = usuarioRepository;
        this.compraService = compraService;
        this.solicitudService = solicitudService;
    }

    @GetMapping("/cliente/inicio")
    public String mostrarInicio(Model model) {

        Authentication auth =
                SecurityContextHolder.getContext().getAuthentication();

        Usuario usuario = usuarioRepository.findByCorreo(auth.getName())
                .orElseThrow(() ->
                    new IllegalArgumentException("Usuario no encontrado."));

        model.addAttribute("nombreUsuario", usuario.getNombres());

        model.addAttribute(
                "totalCompras",
                compraService.listarComprasPorUsuario(usuario.getId()).size());

        model.addAttribute(
                "totalSolicitudes",
                solicitudService.listarPorUsuario(usuario.getId()).size());

        return "cliente/inicio";
    }
}
