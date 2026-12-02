package com.museo.smithsonian.controller;

import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
//import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

import com.museo.smithsonian.dto.LoginDTO;
import com.museo.smithsonian.service.AuthService;

@Controller
public class AuthController {

    private final AuthService authService;

    private final SecurityContextRepository securityContextRepository =
            new HttpSessionSecurityContextRepository();

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // Mostrar formulario de inicio de sesión
    @GetMapping("/login")
    public String mostrarLogin(
            @RequestParam(required = false) String error,
            @RequestParam(required = false) String logout,
            Model model) {

        model.addAttribute("loginDTO", new LoginDTO());

        if (error != null) {
            model.addAttribute("error",
                    "Correo o contraseña incorrectos.");
        }

        if (logout != null) {
            model.addAttribute("mensaje",
                    "Has cerrado sesión correctamente.");
        }

        return "auth/login";
    }

    // Procesar inicio de sesión
    @PostMapping("/login")
    public String iniciarSesion(
            @Valid @ModelAttribute("loginDTO") LoginDTO loginDTO,
            BindingResult result,
            HttpServletRequest request,
            HttpServletResponse response,
            Model model) {

        if (result.hasErrors()) {
            return "auth/login";
        }

        try {

            Authentication authentication = authService.autenticar(
                    loginDTO.getCorreo(),
                    loginDTO.getPassword()
            );
            // Protección contra fijación de sesión
            request.getSession(true);
            request.changeSessionId();
            
            SecurityContext context =
                    SecurityContextHolder.createEmptyContext();

            context.setAuthentication(authentication);

            SecurityContextHolder.setContext(context);

            securityContextRepository.saveContext(
                    context, request, response);

            // Redirigir según el rol del usuario
            if (authentication.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_ADMINISTRADOR"))) {
                return "redirect:/admin/inicio";
            }

            if (authentication.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_EMPLEADO"))) {
                return "redirect:/empleado/inicio";
            }

            return "redirect:/cliente/inicio";

        } catch (AuthenticationException e) {

            SecurityContextHolder.clearContext();

            model.addAttribute("error",
                    "Correo o contraseña incorrectos.");

            return "auth/login";
        }
    }

    // Mostrar formulario de registro
    @GetMapping("/registro")
    public String mostrarRegistro(Model model) {

        model.addAttribute("registroDTO",
                new com.museo.smithsonian.dto.RegistroUsuarioDTO());

        return "auth/registro";
    }
}
