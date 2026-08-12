package com.curso.vacantes.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/** Error de dominio para diferenciar un id inexistente de un fallo del servidor. Retorna 404. */
@ResponseStatus(HttpStatus.NOT_FOUND)
public class VacanteNoEncontradaException extends RuntimeException {

    public VacanteNoEncontradaException(Long id) {
        super("No existe una vacante con id " + id);
    }
}
