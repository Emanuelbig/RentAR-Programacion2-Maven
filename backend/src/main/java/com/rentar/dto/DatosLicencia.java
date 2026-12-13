package com.rentar.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record DatosLicencia(
        @NotBlank(message = "El número de licencia es obligatorio")
        @Size(max = 20, message = "El número de licencia admite hasta 20 caracteres")
        String numero,

        @NotNull(message = "El vencimiento de la licencia es obligatorio")
        LocalDate vencimiento) {
}
