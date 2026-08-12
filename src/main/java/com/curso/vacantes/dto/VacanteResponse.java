package com.curso.vacantes.dto;

/** Datos que la API decide devolver al cliente, con mapeo plano de categoría para evitar ciclos JSON. */
public class VacanteResponse {

    private final Long id;
    private final String titulo;
    private final String empresa;
    private final String descripcion;
    private final Long categoriaId;
    private final String categoriaNombre;

    public VacanteResponse(Long id, String titulo, String empresa, String descripcion, Long categoriaId, String categoriaNombre) {
        this.id = id;
        this.titulo = titulo;
        this.empresa = empresa;
        this.descripcion = descripcion;
        this.categoriaId = categoriaId;
        this.categoriaNombre = categoriaNombre;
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

    public Long getCategoriaId() {
        return categoriaId;
    }

    public String getCategoriaNombre() {
        return categoriaNombre;
    }
}
