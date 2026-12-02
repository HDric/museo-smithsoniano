package com.museo.smithsonian.controller;

import java.time.LocalDateTime;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import com.museo.smithsonian.entity.Usuario;
import com.museo.smithsonian.repository.UsuarioRepository;
import com.museo.smithsonian.service.CompraService;

@Controller
public class CompraController {

    private final CompraService compraService;
    private final UsuarioRepository usuarioRepository;

    public CompraController(
            CompraService compraService,
            UsuarioRepository usuarioRepository) {

        this.compraService = compraService;
        this.usuarioRepository = usuarioRepository;
    }

    // Consultar el historial de compras del cliente
    @GetMapping("/cliente/compras")
    public String historialCompras(Model model) {

        Authentication auth =
                SecurityContextHolder.getContext().getAuthentication();

        Usuario usuario = usuarioRepository.findByCorreo(auth.getName())
                .orElseThrow(() ->
                        new IllegalArgumentException("Usuario no encontrado."));

        model.addAttribute(
                "compras",
                compraService.listarComprasPorUsuario(usuario.getId())
        );

        return "cliente/compras";
    }

    // Consultar todas las compras (empleado)
    @GetMapping("/empleado/compras")
    public String listarCompras(Model model) {

        model.addAttribute(
                "compras",
                compraService.listarCompras()
        );

        return "empleado/compras";
    }

    // Consultar compras entre dos fechas
    @GetMapping("/empleado/compras/fechas")
    public String buscarComprasPorFechas(
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime inicio,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime fin,

            Model model) {

        model.addAttribute(
                "compras",
                compraService.listarComprasPorFechas(inicio, fin)
        );

        model.addAttribute("inicio", inicio);
        model.addAttribute("fin", fin);

        return "empleado/compras";
    }

}
