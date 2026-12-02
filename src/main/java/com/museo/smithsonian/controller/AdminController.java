package com.museo.smithsonian.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.museo.smithsonian.repository.UsuarioRepository;
import com.museo.smithsonian.repository.SolicitudClienteRepository;
import com.museo.smithsonian.repository.BitacoraRepository;
import com.museo.smithsonian.enums.EstadoSolicitud;

@Controller
public class AdminController {

    private final UsuarioRepository usuarioRepository;
    private final SolicitudClienteRepository solicitudRepository;
    private final BitacoraRepository bitacoraRepository;

    public AdminController(
            UsuarioRepository usuarioRepository,
            SolicitudClienteRepository solicitudRepository,
            BitacoraRepository bitacoraRepository) {

        this.usuarioRepository = usuarioRepository;
        this.solicitudRepository = solicitudRepository;
        this.bitacoraRepository = bitacoraRepository;
    }

    @GetMapping("/admin/inicio")
    public String mostrarInicio(Model model) {

        model.addAttribute(
                "totalUsuarios", usuarioRepository.count());

        model.addAttribute(
                "solicitudesPendientes",
                solicitudRepository.findByEstado(
                        EstadoSolicitud.PENDIENTE).size());

        model.addAttribute(
                "totalRegistrosBitacora", bitacoraRepository.count());

        return "admin/inicio";
    }
}
