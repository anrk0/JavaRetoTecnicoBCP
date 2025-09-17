package com.ms.api.customer.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CustomerRequest {
    @NotBlank(message = "nombre es requerido")
    private String nombre;

    @NotBlank(message = "apellidoPaterno es requerido")
    private String apellidoPaterno;

    // puede ser vacío, pero no nulo
    @NotNull(message = "apellidoMaterno no puede ser nulo")
    private String apellidoMaterno = "";

}