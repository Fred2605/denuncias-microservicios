package com.fredyhuatay.denuncias.servicio;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/** Lo que envía quien registra o corrige una denuncia. */
public record DatosDenuncia(
        @NotBlank(message = "El DNI es obligatorio")
        @Pattern(regexp = "\\d{8}", message = "El DNI debe tener 8 dígitos")
        String dni,

        @NotNull(message = "La fecha es obligatoria")
        @PastOrPresent(message = "La fecha no puede ser futura")
        LocalDate fecha,

        @NotBlank(message = "El título es obligatorio")
        @Size(max = 100, message = "El título admite hasta 100 caracteres")
        String titulo,

        @NotBlank(message = "La dirección es obligatoria")
        @Size(max = 200, message = "La dirección admite hasta 200 caracteres")
        String direccion,

        @Size(max = 1000, message = "La descripción admite hasta 1000 caracteres")
        String descripcion) {
}
