package com.curso.vacantes.service;

import com.curso.vacantes.model.Vacante;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.stereotype.Service;

/**
 * Almacén en memoria para concentrar la clase en HTTP y arquitectura.
 * Los datos se reinician cada vez que se detiene la aplicación.
 */
@Service
public class VacanteService {

    private final List<Vacante> vacantes = new ArrayList<>();
    private final AtomicLong secuencia = new AtomicLong(2);

    public VacanteService() {
        vacantes.add(new Vacante(
                1L,
                "Desarrollador Java Junior",
                "Tech Colombia",
                "Apoyar el desarrollo de APIs con Spring Boot"
        ));
        vacantes.add(new Vacante(
                2L,
                "Practicante de desarrollo",
                "Software Escolar",
                "Aprender y colaborar con el equipo de producto"
        ));
    }

    public List<Vacante> listar() {
        return new ArrayList<>(vacantes);
    }

    public Vacante buscarPorId(Long id) {
        return vacantes.stream()
                .filter(vacante -> vacante.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "No existe una vacante con id " + id
                ));
    }

    public Vacante crear(Vacante vacante) {
        vacante.setId(secuencia.incrementAndGet());
        vacantes.add(vacante);
        return vacante;
    }

    public Vacante actualizar(Long id, Vacante datos) {
        Vacante existente = buscarPorId(id);
        existente.setTitulo(datos.getTitulo());
        existente.setEmpresa(datos.getEmpresa());
        existente.setDescripcion(datos.getDescripcion());
        return existente;
    }

    public void eliminar(Long id) {
        Vacante existente = buscarPorId(id);
        vacantes.remove(existente);
    }
}
