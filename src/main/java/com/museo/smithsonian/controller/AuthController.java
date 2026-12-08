
package com.museo.smithsonian.controller;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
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

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

import com.museo.smithsonian.dto.LoginDTO;
import com.museo.smithsonian.entity.Usuario;
import com.museo.smithsonian.repository.UsuarioRepository;
import com.museo.smithsonian.service.AuthService;
import com.museo.smithsonian.service.BitacoraService;
import com.museo.smithsonian.util.ClienteIpResolver;

@Controller
public class AuthController {

    private final AuthService authService;
    private final UsuarioRepository usuarioRepository;
    private final BitacoraService bitacoraService;

    private final SecurityContextRepository securityContextRepository =
            new HttpSessionSecurityContextRepository();

    public AuthController(
            AuthService authService,
            UsuarioRepository usuarioRepository,
            BitacoraService bitacoraService) {
        this.authService = authService;
        this.usuarioRepository = usuarioRepository;
        this.bitacoraService = bitacoraService;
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

            // Limpiar el contexto anterior
            SecurityContextHolder.clearContext();

            // Autenticar al usuario
            Authentication authentication = authService.autenticar(
                    loginDTO.getCorreo().trim(),
                    loginDTO.getPassword()
            );

            if (request.getSession(false) != null) {
                request.changeSessionId();
            }

            // Crear y guardar el contexto de seguridad
            SecurityContext context =
                    SecurityContextHolder.createEmptyContext();

            context.setAuthentication(authentication);

            SecurityContextHolder.setContext(context);

            securityContextRepository.saveContext(
                    context,
                    request,
                    response
            );

            usuarioRepository.findByCorreo(loginDTO.getCorreo().trim()).ifPresent(usuario ->
                    bitacoraService.registrarAccion(
                            "LOGIN_EXITOSO",
                            "Inicio de sesión correcto",
                            ClienteIpResolver.resolver(request),
                            usuario
                    )
            );

            // Redirigir según el rol
            if (authentication.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_ADMINISTRADOR"))) {

                return "redirect:/admin/inicio";
            }

            if (authentication.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_EMPLEADO"))) {

                return "redirect:/empleado/inicio";
            }

            if (authentication.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_CLIENTE"))) {

                return "redirect:/cliente/inicio";
            }

            // Si no tiene un rol reconocido
            SecurityContextHolder.clearContext();
            securityContextRepository.saveContext(
                    SecurityContextHolder.createEmptyContext(),
                    request,
                    response
            );

            return "redirect:/login?error";

        } catch (AuthenticationException e) {

            SecurityContextHolder.clearContext();

            Usuario usuario = usuarioRepository.findByCorreo(loginDTO.getCorreo().trim()).orElse(null);
            bitacoraService.registrarAccion(
                    "LOGIN_FALLIDO",
                    "Intento de inicio de sesión fallido",
                    ClienteIpResolver.resolver(request),
                    usuario
            );

            model.addAttribute("error",
                    "Correo o contraseña incorrectos.");

            return "auth/login";
        }
    }

    // Mostrar formulario de registro
    @GetMapping("/registro")
    public String mostrarRegistro(Model model) {

        model.addAttribute(
                "registroDTO",
                new com.museo.smithsonian.dto.RegistroUsuarioDTO()
        );

        return "auth/registro";
    }
}
