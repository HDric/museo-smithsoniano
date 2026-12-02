package com.museo.smithsonian.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import jakarta.servlet.http.HttpServletRequest;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import jakarta.validation.Valid;

import com.museo.smithsonian.dto.CambiarPasswordDTO;
import com.museo.smithsonian.service.CambiarPasswordService;

@Controller
public class CambiarPasswordController {

    private final CambiarPasswordService cambiarPasswordService;

    public CambiarPasswordController(
            CambiarPasswordService cambiarPasswordService) {

        this.cambiarPasswordService = cambiarPasswordService;
    }

    @GetMapping("/cliente/cambiar-password")
    public String mostrarFormulario(Model model) {

        model.addAttribute("cambiarPassword", new CambiarPasswordDTO());

        return "cliente/cambiar-password";
    }


    @PostMapping("/cliente/cambiar-password")
    public String cambiarPassword(
    		@Valid @ModelAttribute("cambiarPassword") CambiarPasswordDTO dto,
    		BindingResult resultado,
    		RedirectAttributes redirectAttributes,
    		HttpServletRequest request) {

    	if (resultado.hasErrors()) {
    		return "cliente/cambiar-password";
    	}

    	Authentication auth =
    			SecurityContextHolder.getContext().getAuthentication();

    	try {

    		cambiarPasswordService.cambiarPassword(
    				auth.getName(),
    				dto,
    				request.getRemoteAddr()
        );

        redirectAttributes.addFlashAttribute(
                "mensaje",
                "Contraseña actualizada correctamente."
        );

        return "redirect:/cliente/cambiar-password";

    } catch (IllegalArgumentException e) {

        redirectAttributes.addFlashAttribute(
                "error",
                e.getMessage()
        );

        return "redirect:/cliente/cambiar-password";
    }
  }

}
