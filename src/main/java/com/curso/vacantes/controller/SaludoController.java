package com.curso.vacantes.controller;

import com.curso.vacantes.model.SaludoResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalTime;

/**
 * Diagnóstico inicial. El proyecto compila, pero el parámetro nombre todavía
 * no cambia la respuesta: esa es la primera tarea de la clase.
 */
@RestController
@RequestMapping("/api")
public class SaludoController {

    @GetMapping("/saludo")
    public SaludoResponse saludar() {
        // TODO 1: recibir "nombre" con @RequestParam y usarlo en el mensaje.
        // Si no llega el parámetro, utiliza un valor por defecto comprensible.
        return new SaludoResponse("TODO: usar el nombre recibido", LocalTime.now());
    }
}
