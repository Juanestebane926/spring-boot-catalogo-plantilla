package com.curso.catalog.controller;

import com.curso.catalog.model.Product;
import com.curso.catalog.service.ProductService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * CAPA 3 - CONTROLADOR: la puerta de entrada HTTP. EL TEMA CENTRAL DE HOY.
 *
 * En la clase pasada un metodo devolvia un String. Hoy devolvemos OBJETOS y
 * Spring los convierte a JSON solo. Ademas usamos ResponseEntity para controlar
 * el CODIGO DE ESTADO (200, 201, 204, 404), no solo el contenido.
 *
 * @RestController -> lo que devolvemos se serializa a JSON automaticamente.
 * @RequestMapping("/api/products") -> ruta base comun a todos los metodos.
 *
 * COMO RELLENAR: el primer endpoint (findAll) ya esta hecho como EJEMPLO.
 * Completa los TODO usando el patron: pedir al 'service' y armar el
 * ResponseEntity con el estado correcto.
 */
@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService service;

    public ProductController(ProductService service) {
        this.service = service;
    }

    // ===== EJEMPLO YA RESUELTO =====

    /**
     * GET /api/products -> lista todos.
     * ResponseEntity.ok(...) = responder 200 OK con el cuerpo (la lista en JSON).
     */
    @GetMapping
    public ResponseEntity<List<Product>> findAll() {
        return ResponseEntity.ok(service.findAll());
    }

    // ===== TODO: completar siguiendo el patron del ejemplo =====

    /**
     * TODO 9: GET /api/products/{id} -> un producto por id.
     * - Si EXISTE: responder 200 OK con el producto.
     * - Si NO existe: responder 404 Not Found.
     * Pista: el service devuelve un Optional<Product>. Podes hacer:
     *   return service.findById(id)
     *          .map(ResponseEntity::ok)
     *          .orElse(ResponseEntity.notFound().build());
     */
    @GetMapping("/{id}")
    public ResponseEntity<Product> findById(@PathVariable Long id) {
        throw new UnsupportedOperationException("TODO 9: implementar findById");
    }

    /**
     * TODO 10: POST /api/products -> crear un producto.
     * - Responder 201 Created con el producto creado.
     * Pista: @RequestBody convierte el JSON entrante en un Product.
     *   Product created = service.create(product);
     *   return ResponseEntity.status(HttpStatus.CREATED).body(created);
     */
    @PostMapping
    public ResponseEntity<Product> create(@RequestBody Product product) {
        throw new UnsupportedOperationException("TODO 10: implementar create");
    }

    /**
     * TODO 11: PUT /api/products/{id} -> actualizar un producto.
     * - Si NO existe: 404 Not Found.
     * - Si existe: asignarle el id de la URL, guardarlo y responder 200 OK.
     * Pista:
     *   if (!service.exists(id)) return ResponseEntity.notFound().build();
     *   product.setId(id);
     *   return ResponseEntity.ok(service.create(product)); // create hace el save
     */
    @PutMapping("/{id}")
    public ResponseEntity<Product> update(@PathVariable Long id, @RequestBody Product product) {
        throw new UnsupportedOperationException("TODO 11: implementar update");
    }

    /**
     * TODO 12: DELETE /api/products/{id} -> eliminar un producto.
     * - Si NO existe: 404 Not Found.
     * - Si existe: borrarlo y responder 204 No Content (sin cuerpo).
     * Pista:
     *   if (!service.exists(id)) return ResponseEntity.notFound().build();
     *   service.delete(id);
     *   return ResponseEntity.noContent().build();
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        throw new UnsupportedOperationException("TODO 12: implementar delete");
    }
}
