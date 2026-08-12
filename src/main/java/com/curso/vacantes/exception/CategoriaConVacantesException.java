package com.curso.vacantes.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/** Regla de negocio: impide eliminar categorías con vacantes asociadas. Retorna 409 Conflict. */
@ResponseStatus(HttpStatus.CONFLICT)
public class CategoriaConVacantesException extends RuntimeException {

    public CategoriaConVacantesException(Long id) {
        super("No se puede eliminar la categoría con id " + id + " porque tiene vacantes asociadas");
    }
}
