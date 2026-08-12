package com.curso.vacantes.controller;

import com.curso.vacantes.dto.VacanteRequest;
import com.curso.vacantes.dto.VacanteResponse;
import com.curso.vacantes.service.VacanteService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

/** Traduce HTTP a casos de uso; soporta filtros por categoría y empresa. */
@RestController
@RequestMapping("/api/vacantes")
public class VacanteController {

    private final VacanteService vacanteService;

    public VacanteController(VacanteService vacanteService) {
        this.vacanteService = vacanteService;
    }

    @GetMapping
    public ResponseEntity<List<VacanteResponse>> listar(
            @RequestParam(required = false) Long categoriaId,
            @RequestParam(required = false) String empresa) {
        return ResponseEntity.ok(vacanteService.listar(categoriaId, empresa));
    }

    @GetMapping("/{id}")
    public ResponseEntity<VacanteResponse> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(vacanteService.buscarPorId(id));
    }

    @PostMapping
    public ResponseEntity<VacanteResponse> crear(@Valid @RequestBody VacanteRequest request) {
        VacanteResponse response = vacanteService.crear(request);
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(response.getId())
                .toUri();
        return ResponseEntity.created(location).body(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<VacanteResponse> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody VacanteRequest request) {
        return ResponseEntity.ok(vacanteService.actualizar(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        vacanteService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
