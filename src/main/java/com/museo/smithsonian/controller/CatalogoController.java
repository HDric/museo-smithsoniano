package com.museo.smithsonian.controller;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.server.ResponseStatusException;

import com.museo.smithsonian.service.ColeccionService;
import com.museo.smithsonian.service.ExposicionService;

@Controller
public class CatalogoController {

    private final ExposicionService exposicionService;
    private final ColeccionService coleccionService;

    public CatalogoController(
            ExposicionService exposicionService,
            ColeccionService coleccionService) {
        this.exposicionService = exposicionService;
        this.coleccionService = coleccionService;
    }

    @GetMapping("/exposiciones")
    public String listarExposiciones(Model model) {
        model.addAttribute("exposiciones", exposicionService.listarExposicionesActivas());
        return "catalogo/exposiciones";
    }

    @GetMapping("/exposiciones/{id}")
    public String detalleExposicion(@PathVariable Long id, Model model) {
        model.addAttribute("exposicion", exposicionService.buscarActivaPorId(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND)));
        return "catalogo/exposicion-detalle";
    }

    @GetMapping("/colecciones")
    public String listarColecciones(Model model) {
        model.addAttribute("colecciones", coleccionService.listarColeccionesActivas());
        return "catalogo/colecciones";
    }

    @GetMapping("/colecciones/{id}")
    public String detalleColeccion(@PathVariable Long id, Model model) {
        model.addAttribute("coleccion", coleccionService.buscarActivaPorId(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND)));
        return "catalogo/coleccion-detalle";
    }
}
