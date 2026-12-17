package com.rentar.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

public record NuevoDetalleReserva(
        @NotNull(message = "El vehiculo es obligatorio") @Positive Long vehiculoId,
        // Opcional: nafta que se carga ademas de la que ya tiene el auto (null = nada)
        @PositiveOrZero(message = "Los litros a cargar no pueden ser negativos") Integer litrosExtra) {
}
