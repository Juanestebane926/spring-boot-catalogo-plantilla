package com.curso.vacantes.dto;

/** Datos que la API decide devolver al cliente. */
public class VacanteResponse {

    private final Long id;
    private final String titulo;
    private final String empresa;
    private final String descripcion;

    public VacanteResponse(Long id, String titulo, String empresa, String descripcion) {
        this.id = id;
        this.titulo = titulo;
        this.empresa = empresa;
        this.descripcion = descripcion;
    }

    public Long getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getEmpresa() {
        return empresa;
    }

    public String getDescripcion() {
        return descripcion;
    }
}
