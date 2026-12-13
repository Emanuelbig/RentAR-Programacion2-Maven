package com.rentar.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record DatosMedioPago(
        @NotBlank(message = "El banco es obligatorio")
        String banco,

        @Pattern(regexp = "VISA|MASTERCARD|AMEX", message = "La red debe ser VISA, MASTERCARD o AMEX")
        String red,

        @Pattern(regexp = "DEBITO|CREDITO", message = "El tipo debe ser DEBITO o CREDITO")
        String tipo,

        @NotBlank(message = "El titular es obligatorio")
        String titular,

        @Pattern(regexp = "\\d{4}", message = "Ingresá solo los últimos 4 dígitos")
        String ultimos4,

        @Pattern(regexp = "(0[1-9]|1[0-2])/\\d{2}", message = "El vencimiento va como MM/AA")
        String vencimiento) {
}
