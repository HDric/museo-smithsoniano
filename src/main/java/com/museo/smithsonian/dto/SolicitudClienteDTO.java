package com.museo.smithsonian.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class SolicitudClienteDTO {

    @NotBlank(message = "Debe ingresar una descripción de la solicitud.")
    @Size(
        min = 10,
        max = 1000,
        message = "La solicitud debe tener entre 10 y 1000 caracteres."
    )
    private String observaciones;

    public SolicitudClienteDTO() {
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }
}

