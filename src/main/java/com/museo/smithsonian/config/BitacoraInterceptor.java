package com.museo.smithsonian.config;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import com.museo.smithsonian.entity.Usuario;
import com.museo.smithsonian.repository.UsuarioRepository;
import com.museo.smithsonian.service.BitacoraService;
import com.museo.smithsonian.util.ClienteIpResolver;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

@Component
public class BitacoraInterceptor implements HandlerInterceptor {

    private final UsuarioRepository usuarioRepository;
    private final BitacoraService bitacoraService;

    public BitacoraInterceptor(
            UsuarioRepository usuarioRepository,
            BitacoraService bitacoraService) {
        this.usuarioRepository = usuarioRepository;
        this.bitacoraService = bitacoraService;
    }

    @Override
    public void afterCompletion(
            HttpServletRequest request,
            HttpServletResponse response,
            Object handler,
            Exception exception) {

        if (!"GET".equalsIgnoreCase(request.getMethod())) {
            return;
        }

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            return;
        }

        Usuario usuario = usuarioRepository.findByCorreo(authentication.getName())
                .orElseThrow(() -> new IllegalStateException(
                        "No se encontró el usuario autenticado para registrar la consulta."));

        String descripcion = request.getMethod() + " " + request.getRequestURI()
                + " respondió HTTP " + response.getStatus();

        bitacoraService.registrarAccion(
                "CONSULTA_PANTALLA",
                descripcion,
                ClienteIpResolver.resolver(request),
                usuario);
    }
}
