package com.ms.api.customer.model;

import com.azure.spring.data.cosmos.core.mapping.Container;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import org.springframework.data.annotation.Id;

import java.time.OffsetDateTime;
import java.util.UUID;

@Data
@Container(containerName = "Customers")
public class Customer {


    @Id
    private String id;
    private String nombre;
    private String apellidoPaterno;
    private String apellidoMaterno; // no nulo, puede estar vacío
    private OffsetDateTime fechaCreacion;
    private boolean estado;

    public Customer() {
        this.id = UUID.randomUUID().toString();
        this.fechaCreacion = OffsetDateTime.now();
        this.estado = true;
    }
    public String getNombreCompleto() {
        if (apellidoMaterno == null || apellidoMaterno.isBlank()) {
            return nombre + " " + apellidoPaterno;
        }
        return nombre + " " + apellidoPaterno + " " + apellidoMaterno;
    }

}