package com.curso.vacantes.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Datos que el cliente puede enviar para crear o actualizar una vacante. */
public class VacanteRequest {

    @NotBlank(message = "El título es obligatorio")
    @Size(min = 5, max = 80, message = "El título debe tener entre 5 y 80 caracteres")
    private String titulo;

    @NotBlank(message = "La empresa es obligatoria")
    @Size(min = 2, max = 80, message = "La empresa debe tener entre 2 y 80 caracteres")
    private String empresa;

    @NotBlank(message = "La descripción es obligatoria")
    @Size(min = 10, max = 500, message = "La descripción debe tener entre 10 y 500 caracteres")
    private String descripcion;

    @NotNull(message = "El id de la categoría es obligatorio")
    private Long categoriaId;

    public VacanteRequest() {
    }

    public VacanteRequest(String titulo, String empresa, String descripcion, Long categoriaId) {
        this.titulo = titulo;
        this.empresa = empresa;
        this.descripcion = descripcion;
        this.categoriaId = categoriaId;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getEmpresa() {
        return empresa;
    }

    public void setEmpresa(String empresa) {
        this.empresa = empresa;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public Long getCategoriaId() {
        return categoriaId;
    }

    public void setCategoriaId(Long categoriaId) {
        this.categoriaId = categoriaId;
    }
}
