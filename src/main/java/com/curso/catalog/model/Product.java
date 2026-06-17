package com.curso.catalog.model;

import java.math.BigDecimal;

/**
 * MODELO: representa un Producto dentro del sistema.
 *
 * Esta clase YA ESTA LISTA. Es el "molde" de los datos con los que vamos a
 * trabajar. Leela para conocer los campos: id, name, description, price, stock.
 *
 * Nota: el precio es BigDecimal (no double) porque con dinero double pierde
 * precision en los decimales.
 */
public class Product {

    private Long id;
    private String name;
    private String description;
    private BigDecimal price;
    private int stock;

    public Product() {
    }

    public Product(Long id, String name, String description, BigDecimal price, int stock) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.stock = stock;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }
}
