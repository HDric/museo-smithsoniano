package com.museo.smithsonian.service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;

    public AuthService(AuthenticationManager authenticationManager) {
        this.authenticationManager = authenticationManager;
    }

    // Autenticar usuario mediante correo y contraseña
    public Authentication autenticar(String correo, String password) {

        UsernamePasswordAuthenticationToken credenciales =
                new UsernamePasswordAuthenticationToken(correo, password);

        return authenticationManager.authenticate(credenciales);
    }
}

