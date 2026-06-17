package com.curso.catalog.service;

import com.curso.catalog.model.Product;
import com.curso.catalog.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * CAPA 2 - SERVICIO: la logica de negocio. El "cerebro" del medio.
 *
 * El controlador NO tiene logica (solo recibe y responde).
 * El repositorio NO tiene logica (solo guarda y recupera).
 * El servicio coordina: le pide datos al repositorio y aplica las reglas.
 *
 * INYECCION POR CONSTRUCTOR: pedimos el ProductRepository como parametro del
 * constructor y Spring nos lo entrega solo. No hacemos 'new' a mano.
 *
 * COMO RELLENAR: findAll() ya esta hecho como EJEMPLO. Completa los TODO
 * delegando en 'repository', igual que el ejemplo.
 */
@Service
public class ProductService {

    private final ProductRepository repository;

    public ProductService(ProductRepository repository) {
        this.repository = repository;
    }

    // ===== EJEMPLO YA RESUELTO =====

    /** Devuelve todos los productos. Fijate como simplemente delega en el repo. */
    public List<Product> findAll() {
        return repository.findAll();
    }

    // ===== TODO: completar delegando en 'repository' =====

    /**
     * TODO 5: devolver un producto por id (puede no existir).
     * Pista: return repository.findById(id);  (ya devuelve Optional)
     */
    public Optional<Product> findById(Long id) {
        throw new UnsupportedOperationException("TODO 5: implementar findById");
    }

    /**
     * TODO 6: crear un producto.
     * Pista: return repository.save(product);
     */
    public Product create(Product product) {
        throw new UnsupportedOperationException("TODO 6: implementar create");
    }

    /**
     * TODO 7: eliminar un producto por id.
     * Pista: repository.deleteById(id);
     */
    public void delete(Long id) {
        throw new UnsupportedOperationException("TODO 7: implementar delete");
    }

    /**
     * TODO 8 (opcional): saber si un producto existe. Lo vamos a usar en el
     * controlador para decidir entre responder 404 o no.
     * Pista: return repository.existsById(id);
     */
    public boolean exists(Long id) {
        throw new UnsupportedOperationException("TODO 8: implementar exists");
    }
}
