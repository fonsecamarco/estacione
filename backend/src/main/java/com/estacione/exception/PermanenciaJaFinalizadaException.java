package com.estacione.exception;

public class PermanenciaJaFinalizadaException extends RuntimeException {

    public PermanenciaJaFinalizadaException(String message) {
        super(message);
    }
}