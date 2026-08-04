package com.curso.vacantes.repository;

import com.curso.vacantes.model.Vacante;
import org.springframework.data.jpa.repository.JpaRepository;

/** Spring Data genera la implementación CRUD en tiempo de ejecución. */
public interface VacanteRepository extends JpaRepository<Vacante, Long> {
}
