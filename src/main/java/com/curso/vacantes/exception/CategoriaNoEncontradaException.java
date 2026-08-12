package com.curso.vacantes.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/** Excepción lanzada cuando una categoría solicitada no existe. Retorna 404 Not Found. */
@ResponseStatus(HttpStatus.NOT_FOUND)
public class CategoriaNoEncontradaException extends RuntimeException {

    public CategoriaNoEncontradaException(Long id) {
        super("No existe una categoría con el id " + id);
    }
}
