package com.natymoo.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

public record ValidarCuponRequest(
        @NotBlank(message = "El codigo del cupon es obligatorio")
        String codigo,

        @PositiveOrZero(message = "El subtotal no puede ser negativo")
        BigDecimal subtotal
) {
}