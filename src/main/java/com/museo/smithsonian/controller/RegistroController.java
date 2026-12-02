
package com.museo.smithsonian.controller;

import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

import com.museo.smithsonian.dto.RegistroUsuarioDTO;
import com.museo.smithsonian.entity.Rol;
import com.museo.smithsonian.entity.Usuario;
import com.museo.smithsonian.enums.RolNombre;
import com.museo.smithsonian.repository.RolRepository;
import com.museo.smithsonian.service.UsuarioService;

@Controller
public class RegistroController {

    private final UsuarioService usuarioService;
    private final RolRepository rolRepository;

    public RegistroController(
            UsuarioService usuarioService,
            RolRepository rolRepository) {

        this.usuarioService = usuarioService;
        this.rolRepository = rolRepository;
    }

    @PostMapping("/registro")
    public String registrarUsuario(
            @Valid @ModelAttribute("registroDTO") RegistroUsuarioDTO registroDTO,
            BindingResult result,
            RedirectAttributes redirectAttributes,
            HttpServletRequest request) {

        // Validar los datos ingresados
        if (result.hasErrors()) {
            return "auth/registro";
        }

        try {
            // Buscar el rol CLIENTE
            Rol rolCliente = rolRepository.findByNombre(RolNombre.CLIENTE)
                    .orElseThrow(() -> new IllegalStateException(
                            "El rol CLIENTE no está registrado en el sistema."));

            // Crear el nuevo usuario
            Usuario usuario = new Usuario();

            usuario.setNombres(registroDTO.getNombres());
            usuario.setApellidos(registroDTO.getApellidos());
            usuario.setCorreo(registroDTO.getCorreo().trim());
            usuario.setPassword(registroDTO.getPassword());
            usuario.setRol(rolCliente);
            usuario.setActivo(true);
            usuario.setBloqueado(false);

            // Guardar el usuario
            usuarioService.registrarUsuario(
                    usuario,
                    request.getRemoteAddr()
            );

            redirectAttributes.addFlashAttribute(
                    "mensaje",
                    "Tu registro se realizó correctamente. Ya puedes iniciar sesión."
            );

            return "redirect:/login";

        } catch (IllegalArgumentException e) {

            // Mostrar errores de validación o correo duplicado
            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );

            redirectAttributes.addFlashAttribute(
                    "registroDTO",
                    registroDTO
            );

            return "redirect:/registro";

        } catch (IllegalStateException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "No fue posible completar el registro. Inténtalo más tarde."
            );

            return "redirect:/registro";
        }
    }
}
