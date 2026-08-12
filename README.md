# Clase 6: Relaciones, consultas derivadas y reglas de negocio

Esta guía está escrita para estudiantes que están avanzando en su aprendizaje de Spring Boot. En la clase 5 logramos que las vacantes sobrevivieran al almacenamiento usando Spring Data JPA y H2. En esta clase resolvemos el crecimiento de la aplicación: un sistema real no maneja datos aislados; las vacantes deben pertenecer a una **Categoría** (relación 1 a N), debemos poder buscar ofertas por filtros y debemos aplicar reglas de negocio que protejan la integridad de los datos.

La solución de referencia de esta rama introduce la relación JPA entre `Categoria` y `Vacante`, el uso de *query methods* por nombre en los repositorios, reglas de negocio en el Service (como impedir la eliminación de una categoría con vacantes activas) y el uso estricto de DTOs para evitar ciclos infinitos en las respuestas JSON (`StackOverflowError`).

---

## Antes de empezar: qué rama usar

La rama `clase-6` contiene la solución de referencia terminada para el docente. Para que el estudiante construya la solución paso a paso, usa la rama `clase-5` como punto de partida:

~~~bash
git switch clase-5
~~~

La diferencia entre ambas ramas sirve como mapa de revisión:

~~~bash
git diff clase-5..clase-6 -- src/main
~~~

No avances a la siguiente etapa hasta que la comprobación de la etapa actual funcione. Si algo falla, vuelve a la última etapa aprobada.

---

## Qué aprenderemos

Al terminar esta clase podrás:

1. **Modelar una relación relacional en JPA**: Crear las entidades `Categoria` y `Vacante` vinculadas con `@ManyToOne` y `@JoinColumn`.
2. **Evitar ciclos infinitos en respuestas JSON**: Entender por qué nunca debemos serializar entidades relacionadas directamente y cómo los DTOs planos (`categoriaId`, `categoriaNombre`) cortan el bucle.
3. **Crear consultas derivadas (*Query Methods*)**: Escribir métodos de búsqueda en las interfaces de repositorio por nombre (`findByCategoriaId`, `findByEmpresaContainingIgnoreCase`, `existsByCategoriaId`) sin escribir SQL manual.
4. **Implementar reglas de negocio transaccionales**: Colocar la lógica de decisión en la capa `Service` (bloquear la eliminación de categorías que contienen vacantes activas y responder con `409 Conflict`).
5. **Exponer filtros en el controlador REST**: Recibir parámetros opcionales en la URL mediante `@RequestParam` (`GET /api/vacantes?categoriaId=1` o `GET /api/vacantes?empresa=Tech`).

---

## Requisitos

- JDK 17 o superior.
- Maven 3.8+ o el Maven integrado en su IDE (VSCode, NetBeans, IntelliJ).
- Visual Studio Code con la extensión **Thunder Client** o archivo `.http`.
- Puerto 8080 libre.

---

## Ejecutar la solución de referencia

~~~bash
mvn clean package
mvn spring-boot:run
~~~

La API queda disponible en:
- `http://localhost:8080/api/vacantes`
- `http://localhost:8080/api/categorias`
- Consola H2: `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:mem:vacantesdb`, Usuario: `sa`, Contraseña: en blanco).

---

## El recorrido que debemos entender

~~~text
GET /api/vacantes?categoriaId=1
       |
       v
VacanteController   recibe el parámetro opcional @RequestParam Long categoriaId
       |
       v
VacanteService      evalúa la intención y decide llamar a findByCategoriaId
       |
       v
VacanteRepository   ejecuta la consulta derivada en Spring Data JPA
       |
       v
Tabla VACANTES      filtra las filas por la llave foránea categoria_id
       |
       v
VacanteResponse     mapea los campos de forma plana (id, titulo, categoriaId, categoriaNombre)
~~~

---

## Etapa 0 — Comprobar el punto de partida (clase-5)

Desde la rama `clase-5`:
1. Arranca la aplicación y ejecuta `GET http://localhost:8080/api/vacantes`.
2. Confirma que la API devuelve las vacantes sembradas en la clase anterior.
3. Observa que las vacantes no tienen ninguna categoría asignada. Ese es el punto de partida.

---

## Etapa 1 — Crear la entidad Categoria

Crea el archivo `src/main/java/com/curso/vacantes/model/Categoria.java`:

~~~java
package com.curso.vacantes.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "categorias")
public class Categoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String nombre;

    protected Categoria() {
        // JPA requiere constructor sin argumentos
    }

    public Categoria(String nombre) {
        this.nombre = nombre;
    }

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
}
~~~

**Punto de control 1:** Compila el proyecto con `mvn test-compile`. Si muestra error de importación, verifica los paquetes de `jakarta.persistence.*`.

---

## Etapa 2 — Relacionar Vacante con Categoria

Abre `src/main/java/com/curso/vacantes/model/Vacante.java` y agrega el atributo de relación:

~~~java
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "categoria_id", nullable = false)
    private Categoria categoria;
~~~

Actualiza el constructor de `Vacante` para recibir la `Categoria` y agrega sus métodos getter y setter:

~~~java
    public Vacante(String titulo, String empresa, String descripcion, Categoria categoria) {
        this.titulo = titulo;
        this.empresa = empresa;
        this.descripcion = descripcion;
        this.categoria = categoria;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public void setCategoria(Categoria categoria) {
        this.categoria = categoria;
    }
~~~

**¿Por qué @ManyToOne en Vacante?**
Porque muchas vacantes pertenecen a una sola categoría. La tabla `vacantes` es el **lado propietario** de la relación y contendrá la columna con la llave foránea (`categoria_id`).

---

## Etapa 3 — DTOs y prevención de ciclos JSON

Si devolviéramos la entidad `Categoria` completa dentro de `Vacante`, y a su vez `Categoria` tuviera una lista de vacantes, Jackson intentaría serializar en bucle produciendo un error `StackOverflowError`. La solución limpia y profesional es usar DTOs de frontera planos.

1. **Crear `CategoriaRequest.java`** (`dto/CategoriaRequest.java`):

~~~java
package com.curso.vacantes.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class CategoriaRequest {

    @NotBlank(message = "El nombre de la categoría es obligatorio")
    @Size(max = 100, message = "El nombre no puede superar los 100 caracteres")
    private String nombre;

    public CategoriaRequest() {}

    public CategoriaRequest(String nombre) {
        this.nombre = nombre;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
}
~~~

2. **Crear `CategoriaResponse.java`** (`dto/CategoriaResponse.java`):

~~~java
package com.curso.vacantes.dto;

public class CategoriaResponse {

    private Long id;
    private String nombre;

    public CategoriaResponse() {}

    public CategoriaResponse(Long id, String nombre) {
        this.id = id;
        this.nombre = nombre;
    }

    public Long getId() { return id; }
    public String getNombre() { return nombre; }
}
~~~

3. **Actualizar `VacanteRequest.java`**: Añadir `@NotNull private Long categoriaId;`.
4. **Actualizar `VacanteResponse.java`**: Añadir los campos `Long categoriaId` y `String categoriaNombre`.

**Punto de control 3:** Los DTOs aíslan la base de datos de la respuesta HTTP. La respuesta de una vacante incluirá `"categoriaId": 1` y `"categoriaNombre": "Tecnología"`.

---

## Etapa 4 — Repositorios y Query Methods

1. **Crear `CategoriaRepository.java`** (`repository/CategoriaRepository.java`):

~~~java
package com.curso.vacantes.repository;

import com.curso.vacantes.model.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {
    boolean existsByNombreIgnoreCase(String nombre);
}
~~~

2. **Actualizar `VacanteRepository.java`** (`repository/VacanteRepository.java`):

~~~java
package com.curso.vacantes.repository;

import com.curso.vacantes.model.Vacante;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VacanteRepository extends JpaRepository<Vacante, Long> {

    List<Vacante> findByCategoriaId(Long categoriaId);

    List<Vacante> findByEmpresaContainingIgnoreCase(String empresa);

    boolean existsByCategoriaId(Long categoriaId);
}
~~~

**¿Cómo funcionan los Query Methods?**
Spring Data JPA lee el nombre del método en español/inglés (`findByCategoriaId`) y genera automáticamente la consulta SQL en tiempo de ejecución (`WHERE categoria_id = ?`).

---

## Etapa 5 — Excepciones y Reglas con Estados HTTP

1. **`CategoriaNoEncontradaException.java`**:

~~~java
package com.curso.vacantes.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class CategoriaNoEncontradaException extends RuntimeException {
    public CategoriaNoEncontradaException(Long id) {
        super("No existe una categoría con el id " + id);
    }
}
~~~

2. **`CategoriaConVacantesException.java`**:

~~~java
package com.curso.vacantes.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class CategoriaConVacantesException extends RuntimeException {
    public CategoriaConVacantesException(Long id) {
        super("No se puede eliminar la categoría con id " + id + " porque tiene vacantes asociadas");
    }
}
~~~

---

## Etapa 6 — Capa de Servicios (Service)

1. **Crear `CategoriaService.java`**:

~~~java
package com.curso.vacantes.service;

import com.curso.vacantes.dto.CategoriaRequest;
import com.curso.vacantes.dto.CategoriaResponse;
import com.curso.vacantes.exception.CategoriaConVacantesException;
import com.curso.vacantes.exception.CategoriaNoEncontradaException;
import com.curso.vacantes.model.Categoria;
import com.curso.vacantes.repository.CategoriaRepository;
import com.curso.vacantes.repository.VacanteRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;
    private final VacanteRepository vacanteRepository;

    public CategoriaService(CategoriaRepository categoriaRepository, VacanteRepository vacanteRepository) {
        this.categoriaRepository = categoriaRepository;
        this.vacanteRepository = vacanteRepository;
    }

    @Transactional(readOnly = true)
    public List<CategoriaResponse> listar() {
        return categoriaRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public CategoriaResponse buscarPorId(Long id) {
        return toResponse(buscarEntidad(id));
    }

    @Transactional
    public CategoriaResponse crear(CategoriaRequest request) {
        Categoria categoria = new Categoria(request.getNombre());
        return toResponse(categoriaRepository.save(categoria));
    }

    @Transactional
    public void eliminar(Long id) {
        Categoria categoria = buscarEntidad(id);

        // Regla de negocio: impedir eliminación de categoría si contiene vacantes asociadas
        if (vacanteRepository.existsByCategoriaId(id)) {
            throw new CategoriaConVacantesException(id);
        }

        categoriaRepository.delete(categoria);
    }

    public Categoria buscarEntidad(Long id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new CategoriaNoEncontradaException(id));
    }

    private CategoriaResponse toResponse(Categoria categoria) {
        return new CategoriaResponse(categoria.getId(), categoria.getNombre());
    }
}
~~~

2. **Actualizar `VacanteService.java`**:
   - Modificar `listar(Long categoriaId, String empresa)` para usar los query methods filtrados.
   - En `crear` y `actualizar`, buscar la `Categoria` con `categoriaService.buscarEntidad(request.getCategoriaId())`.

---

## Etapa 7 — Controladores REST

1. **Crear `CategoriaController.java`** (`controller/CategoriaController.java`):

~~~java
package com.curso.vacantes.controller;

import com.curso.vacantes.dto.CategoriaRequest;
import com.curso.vacantes.dto.CategoriaResponse;
import com.curso.vacantes.service.CategoriaService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/categorias")
public class CategoriaController {

    private final CategoriaService categoriaService;

    public CategoriaController(CategoriaService categoriaService) {
        this.categoriaService = categoriaService;
    }

    @GetMapping
    public ResponseEntity<List<CategoriaResponse>> listar() {
        return ResponseEntity.ok(categoriaService.listar());
    }

    @GetMapping("/{id}")
    public ResponseEntity<CategoriaResponse> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(categoriaService.buscarPorId(id));
    }

    @PostMapping
    public ResponseEntity<CategoriaResponse> crear(@Valid @RequestBody CategoriaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(categoriaService.crear(request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        categoriaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
~~~

2. **Actualizar `VacanteController.java`**:

~~~java
    @GetMapping
    public ResponseEntity<List<VacanteResponse>> listar(
            @RequestParam(required = false) Long categoriaId,
            @RequestParam(required = false) String empresa) {
        return ResponseEntity.ok(vacanteService.listar(categoriaId, empresa));
    }
~~~

---

## Etapa 8 — Datos de prueba y comprobación

Abre `DataInitializer.java` y asegúrate de sembrar categorías ("Tecnología", "Administración") y asignar las vacantes a sus categorías al iniciar.

Prueba con `requests.http` o Thunder Client:
1. `GET http://localhost:8080/api/categorias` -> Retorna categorías sembradas.
2. `GET http://localhost:8080/api/vacantes?categoriaId=1` -> Retorna vacantes de tecnología.
3. `GET http://localhost:8080/api/vacantes?empresa=Tech` -> Retorna vacantes con "Tech".
4. `DELETE http://localhost:8080/api/categorias/1` -> Devuelve `409 Conflict` (bloqueado por regla de negocio).

---

## Diagnóstico de errores frecuentes

- **StackOverflowError al hacer GET**: No usaste un DTO plano y la entidad `Categoria` devolvió `Vacante` y viceversa en un bucle infinito.
- **`categoria_id` cannot be null**: Intentaste guardar una `Vacante` enviando un `categoriaId` inválido o nulo.
- **409 Conflict inesperado**: La regla de eliminación está funcionando correctamente cuando intentas eliminar una categoría que posee vacantes registradas.

---

## Prompt del Tutor de IA

Si requieres asistencia interactiva mientras realizas este ejercicio, puedes copiar y usar el prompt incluido en el proyecto en [`docs/PROMPT-TUTOR-IA-CLASE-6.md`](docs/PROMPT-TUTOR-IA-CLASE-6.md). El asistente te guiará paso a paso **iniciando cada mensaje con una instrucción corta de acción**.
