package com.fredyhuatay.denuncias.web;

import com.fredyhuatay.denuncias.dominio.Denuncia;

import java.time.Instant;
import java.time.LocalDate;

/** Lo que devuelve la API: los datos de la denuncia y cuándo se registró o modificó. */
public record DenunciaResponse(
        Long id,
        String dni,
        LocalDate fecha,
        String titulo,
        String direccion,
        String descripcion,
        Instant creadaEn,
        Instant actualizadaEn) {

    static DenunciaResponse de(Denuncia d) {
        return new DenunciaResponse(
                d.getId(), d.getDni(), d.getFecha(), d.getTitulo(), d.getDireccion(), d.getDescripcion(),
                d.getCreadaEn(), d.getActualizadaEn());
    }
}
