package com.curso.vacantes.model;

/**
 * Modelo de dominio de una vacante.
 *
 * En el punto de partida se usa directamente en la API. Durante la clase se
 * crearán DTO de entrada y salida para evitar acoplar el contrato HTTP al modelo.
 */
public class Vacante {

    private Long id;
    private String titulo;
    private String empresa;
    private String descripcion;

    public Vacante() {
    }

    public Vacante(Long id, String titulo, String empresa, String descripcion) {
        this.id = id;
        this.titulo = titulo;
        this.empresa = empresa;
        this.descripcion = descripcion;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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
}
