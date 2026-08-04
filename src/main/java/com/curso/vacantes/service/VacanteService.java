package com.curso.vacantes.service;

import com.curso.vacantes.dto.VacanteRequest;
import com.curso.vacantes.dto.VacanteResponse;
import com.curso.vacantes.exception.VacanteNoEncontradaException;
import com.curso.vacantes.model.Vacante;
import com.curso.vacantes.repository.VacanteRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Casos de uso: convierte DTO, coordina la entidad y usa el repositorio. */
@Service
public class VacanteService {

    private final VacanteRepository vacanteRepository;

    public VacanteService(VacanteRepository vacanteRepository) {
        this.vacanteRepository = vacanteRepository;
    }

    @Transactional(readOnly = true)
    public List<VacanteResponse> listar() {
        return vacanteRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public VacanteResponse buscarPorId(Long id) {
        return toResponse(buscarEntidad(id));
    }

    @Transactional
    public VacanteResponse crear(VacanteRequest request) {
        Vacante vacante = new Vacante(
                request.getTitulo(),
                request.getEmpresa(),
                request.getDescripcion()
        );
        return toResponse(vacanteRepository.save(vacante));
    }

    @Transactional
    public VacanteResponse actualizar(Long id, VacanteRequest request) {
        Vacante vacante = buscarEntidad(id);
        vacante.setTitulo(request.getTitulo());
        vacante.setEmpresa(request.getEmpresa());
        vacante.setDescripcion(request.getDescripcion());
        return toResponse(vacanteRepository.save(vacante));
    }

    @Transactional
    public void eliminar(Long id) {
        Vacante vacante = buscarEntidad(id);
        vacanteRepository.delete(vacante);
    }

    private Vacante buscarEntidad(Long id) {
        return vacanteRepository.findById(id)
                .orElseThrow(() -> new VacanteNoEncontradaException(id));
    }

    private VacanteResponse toResponse(Vacante vacante) {
        return new VacanteResponse(
                vacante.getId(),
                vacante.getTitulo(),
                vacante.getEmpresa(),
                vacante.getDescripcion()
        );
    }
}
