package com.museo.smithsonian.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.museo.smithsonian.service.BitacoraService;

@Controller
public class BitacoraController {

    private final BitacoraService bitacoraService;

    public BitacoraController(BitacoraService bitacoraService) {
        this.bitacoraService = bitacoraService;
    }

    // Mostrar todos los registros de la bitácora
    @GetMapping("/admin/bitacora")
    public String listarBitacora(Model model) {

        model.addAttribute(
                "registros",
                bitacoraService.listarRegistros()
        );

        return "admin/bitacora";
    }

    // Buscar registros por tipo de acción
    @GetMapping("/admin/bitacora/buscar")
    public String buscarPorAccion(
            @RequestParam(required = false) String accion,
            Model model) {

        if (accion == null || accion.trim().isEmpty()) {
            model.addAttribute(
                    "registros",
                    bitacoraService.listarRegistros()
            );
        } else {
            model.addAttribute(
                    "registros",
                    bitacoraService.buscarPorAccion(accion)
            );
        }

        model.addAttribute("accion", accion);

        return "admin/bitacora";
    }
}
