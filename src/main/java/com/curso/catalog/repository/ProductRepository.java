package com.curso.catalog.repository;

import com.curso.catalog.model.Product;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * CAPA 1 - REPOSITORIO: guarda y recupera datos.
 *
 * Por ahora guardamos todo en memoria, en un Map. Todavia NO hay base de datos.
 * El resto de la app no se entera: solo ve estos metodos (findAll, findById...).
 *
 * COMO RELLENAR: el metodo findAll() ya esta hecho como EJEMPLO. Mira como
 * trabaja con el Map 'data' y completa los TODO siguiendo ese mismo estilo.
 */
@Repository
public class ProductRepository {

    private final Map<Long, Product> data = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong(0);

    /** Datos de ejemplo al arrancar. Ya esta listo, no lo toques. */
    @PostConstruct
    void seed() {
        save(new Product(null, "Teclado mecanico", "Switches azules", new BigDecimal("120000"), 15));
        save(new Product(null, "Mouse inalambrico", "6 botones", new BigDecimal("80000"), 30));
        save(new Product(null, "Monitor 24 pulgadas", "Full HD", new BigDecimal("450000"), 8));
    }

    // ===== EJEMPLO YA RESUELTO =====

    /** Devuelve todos los productos como lista. */
    public List<Product> findAll() {
        return new ArrayList<>(data.values());
    }

    // ===== TODO: completar siguiendo el ejemplo de arriba =====

    /**
     * TODO 1: devolver un producto por su id.
     * Pista: data.get(id) puede devolver null. Envolvelo en Optional para
     * representar "puede que no exista": return Optional.ofNullable(...).
     */
    public Optional<Product> findById(Long id) {
        throw new UnsupportedOperationException("TODO 1: implementar findById");
    }

    /**
     * TODO 2: guardar un producto.
     * Pista: si product.getId() es null, asignale uno nuevo con
     * sequence.incrementAndGet() (simula el autoincrement de una BD).
     * Despues hace data.put(product.getId(), product) y devolve el product.
     */
    public Product save(Product product) {
        throw new UnsupportedOperationException("TODO 2: implementar save");
    }

    /**
     * TODO 3: eliminar un producto por id.
     * Pista: data.remove(id).
     */
    public void deleteById(Long id) {
        throw new UnsupportedOperationException("TODO 3: implementar deleteById");
    }

    /**
     * TODO 4: indicar si existe un producto con ese id.
     * Pista: data.containsKey(id).
     */
    public boolean existsById(Long id) {
        throw new UnsupportedOperationException("TODO 4: implementar existsById");
    }
}
