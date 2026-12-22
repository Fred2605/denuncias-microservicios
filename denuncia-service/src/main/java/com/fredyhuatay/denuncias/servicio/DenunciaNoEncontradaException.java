package com.fredyhuatay.denuncias.servicio;

public class DenunciaNoEncontradaException extends RuntimeException {

    public DenunciaNoEncontradaException(Long id) {
        super("No existe la denuncia " + id);
    }
}
