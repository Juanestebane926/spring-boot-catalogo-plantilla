package com.curso.vacantes.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Entidad que JPA guarda en la tabla VACANTES.
 *
 * Esta clase representa el dominio y la persistencia. No es el contrato HTTP:
 * para eso usamos VacanteRequest y VacanteResponse.
 */
@Entity
@Table(name = "vacantes")
public class Vacante {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String titulo;
    private String empresa;
    private String descripcion;

    protected Vacante() {
        // JPA necesita un constructor sin argumentos.
    }

    public Vacante(String titulo, String empresa, String descripcion) {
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
