package com.curso.vacantes.controller;

import com.curso.vacantes.model.Categoria;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Esqueleto de práctica. Al iniciar la plantilla estos métodos todavía no son
 * endpoints. Agrega las anotaciones indicadas en la guía, prueba y luego mueve
 * la regla de normalización a CategoriaService.
 */
@RestController
@RequestMapping("/api/categorias")
public class CategoriaController {

    // TODO 2: convertirlo en GET /{id} y recibir id con @PathVariable.
    public Categoria buscarPorId(Long id) {
        return new Categoria(id, "Categoría de ejemplo");
    }

    // TODO 3: convertirlo en POST y recibir la categoría con @RequestBody.
    public Categoria recibir(Categoria categoria) {
        // TODO 4: crear CategoriaService, inyectarlo y delegar allí la regla.
        return categoria;
    }
}
