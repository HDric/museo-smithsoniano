
package com.museo.smithsonian.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class InicioController {

    // Mostrar la página principal del museo
    @GetMapping({"/", "/museo-smithsoniano"})
    public String inicio() {
        return "index";
    }

}
