package com.museo.smithsonian.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.museo.smithsonian.repository.ProductoRepository;
import com.museo.smithsonian.repository.ExposicionRepository;
import com.museo.smithsonian.repository.ColeccionRepository;

@Controller
public class EmpleadoController {

    private final ProductoRepository productoRepository;
    private final ExposicionRepository exposicionRepository;
    private final ColeccionRepository coleccionRepository;

    public EmpleadoController(
            ProductoRepository productoRepository,
            ExposicionRepository exposicionRepository,
            ColeccionRepository coleccionRepository) {

        this.productoRepository = productoRepository;
        this.exposicionRepository = exposicionRepository;
        this.coleccionRepository = coleccionRepository;
    }

    @GetMapping("/empleado/inicio")
    public String mostrarInicio(Model model) {

        model.addAttribute(
                "totalProductos", productoRepository.count());

        model.addAttribute(
                "totalExposiciones", exposicionRepository.count());

        model.addAttribute(
                "totalColecciones", coleccionRepository.count());

        return "empleado/inicio";
    }
}

