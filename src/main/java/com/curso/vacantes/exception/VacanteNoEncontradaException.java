package com.curso.vacantes.exception;

/** Error de dominio para diferenciar un id inexistente de un fallo del servidor. */
public class VacanteNoEncontradaException extends RuntimeException {

    public VacanteNoEncontradaException(Long id) {
        super("No existe una vacante con id " + id);
    }
}
