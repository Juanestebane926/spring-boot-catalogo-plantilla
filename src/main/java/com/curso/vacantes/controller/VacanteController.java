package com.curso.vacantes.controller;

import com.curso.vacantes.model.Vacante;
import com.curso.vacantes.service.VacanteService;
import java.util.List;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * API inicial funcional, pero deliberadamente incompleta.
 *
 * Aún no usa DTO, validación, ResponseEntity ni manejo global de errores.
 * Esas mejoras forman parte de las etapas de la clase.
 */
@RestController
@RequestMapping("/api/vacantes")
public class VacanteController {

    private final VacanteService vacanteService;

    public VacanteController(VacanteService vacanteService) {
        this.vacanteService = vacanteService;
    }

    @GetMapping
    public List<Vacante> listar() {
        return vacanteService.listar();
    }

    @GetMapping("/{id}")
    public Vacante buscarPorId(@PathVariable Long id) {
        return vacanteService.buscarPorId(id);
    }

    @PostMapping
    public Vacante crear(@RequestBody Vacante vacante) {
        return vacanteService.crear(vacante);
    }

    @PutMapping("/{id}")
    public Vacante actualizar(@PathVariable Long id, @RequestBody Vacante vacante) {
        return vacanteService.actualizar(id, vacante);
    }

    @DeleteMapping("/{id}")
    public void eliminar(@PathVariable Long id) {
        vacanteService.eliminar(id);
    }
}
