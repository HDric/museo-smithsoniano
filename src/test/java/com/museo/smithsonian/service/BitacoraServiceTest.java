package com.museo.smithsonian.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verifyNoInteractions;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.museo.smithsonian.repository.BitacoraRepository;

@ExtendWith(MockitoExtension.class)
class BitacoraServiceTest {

    @Mock
    private BitacoraRepository bitacoraRepository;

    @InjectMocks
    private BitacoraService bitacoraService;

    @Test
    void registrarAccionRejectsMissingIpBeforeSaving() {
        assertThrows(IllegalArgumentException.class, () ->
                bitacoraService.registrarAccion("PRUEBA", "Descripción", null, null));

        verifyNoInteractions(bitacoraRepository);
    }

    @Test
    void registrarAccionRejectsBlankIpBeforeSaving() {
        assertThrows(IllegalArgumentException.class, () ->
                bitacoraService.registrarAccion("PRUEBA", "Descripción", "  ", null));

        verifyNoInteractions(bitacoraRepository);
    }
}
