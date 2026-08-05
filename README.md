# Clase 5: guardar la API de vacantes en una base de datos

Esta guía está escrita para estudiantes que apenas están empezando con Spring Boot. La clase parte de la API REST de la clase 4 y resuelve un problema concreto: las vacantes viven en una lista en memoria, por lo que desaparecen cuando la aplicación se reinicia.

La solución de referencia de esta rama usa Spring Data JPA y H2. El objetivo no es memorizar anotaciones: es seguir una petición, identificar qué capa cambia y comprobar con una prueba que los datos realmente quedan guardados.

## Antes de empezar: qué rama usar

La rama clase-5 contiene la solución de referencia terminada para el docente. Para que el estudiante construya la solución paso a paso, usa la rama clase-4 como punto de partida:

~~~bash
git switch clase-4
~~~

La diferencia entre ambas ramas sirve como mapa de revisión:

~~~bash
git diff clase-4..clase-5 -- pom.xml src/main
~~~

No avances a la siguiente etapa hasta que la comprobación de la etapa actual funcione. Si algo falla, vuelve a la última etapa aprobada.

## Qué aprenderemos

Al terminar podrás:

- explicar por qué una lista en memoria no es persistencia;
- convertir un modelo Java en una entidad JPA;
- crear un JpaRepository sin escribir el SQL básico;
- cambiar el Service para usar el repositorio, manteniendo el Controller;
- conservar DTO, validación y errores mientras cambia el almacenamiento;
- verificar con Thunder Client en Visual Studio Code que un registro sobrevive a una consulta y a un reinicio;
- leer un error de configuración de Spring y formular una hipótesis antes de pedir ayuda a una IA.

## Requisitos

- JDK 17 o superior;
- Maven 3.8 o el Maven integrado en NetBeans/IntelliJ;
- Visual Studio Code con Thunder Client o curl;
- puerto 8080 libre.

No necesitas instalar MySQL. H2 corre dentro de la aplicación y se usa en memoria para que toda la clase sea reproducible en los computadores del aula.

## Ejecutar la solución de referencia

~~~bash
mvn clean package
mvn spring-boot:run
~~~

En NetBeans, abre el proyecto Maven y ejecuta com.curso.vacantes.VacantesApplication.

La API queda en http://localhost:8080/api/vacantes y la consola opcional de H2 en http://localhost:8080/h2-console.

La configuración de H2 es:

| Campo | Valor |
| --- | --- |
| JDBC URL | jdbc:h2:mem:vacantesdb |
| Usuario | sa |
| Contraseña | vacía |
| Driver | org.h2.Driver |

La base es temporal: create-drop crea las tablas al arrancar y las elimina al detener la aplicación. Esto es intencional para la clase; una base de datos real se verá más adelante.

## El recorrido que debemos entender

~~~text
POST /api/vacantes
       |
       v
VacanteController  recibe JSON, valida y decide el estado HTTP
       |
       v
VacanteService     convierte DTO, aplica el caso de uso
       |
       v
VacanteRepository  usa JPA para hablar con la base de datos
       |
       v
Tabla VACANTES     conserva la fila mientras la app está encendida
~~~

El Controller no conoce SQL. El Repository no decide códigos HTTP. El Service coordina el caso de uso. Esta separación permite cambiar la lista en memoria por JPA sin reescribir las rutas.

## Estado inicial de la clase 4

En clase-4, el proyecto tiene aproximadamente esta estructura:

~~~text
src/main/java/com/curso/vacantes/
├── controller/VacanteController.java
├── model/Vacante.java
└── service/VacanteService.java
~~~

El Service guarda una List<Vacante>. Para la clase 5 esa lista desaparecerá. El contrato HTTP no debe cambiar de manera accidental: seguiremos usando /api/vacantes, DTO y los estados 200, 201, 204, 400 y 404.

### Pre-requisito de la clase 4

Antes de comenzar, verifica que tu versión de clase 4 ya tenga
VacanteRequest, VacanteResponse, @Valid y ResponseEntity. La clase 4 cubrió
esas verificaciones y los códigos HTTP. Si tu checkout todavía recibe
Vacante directamente en el Controller, termina primero las etapas de DTO,
validación y estados HTTP de la guía de clase 4. No crees todavía
GlobalExceptionHandler: ese concepto se introduce en la etapa 7 de esta guía.

## Etapa 0 — comprobar el problema

Desde la rama clase-4:

1. Ejecuta mvn clean package.
2. Arranca la aplicación.
3. Ejecuta:

~~~bash
curl -i http://localhost:8080/api/vacantes
~~~

4. Crea una vacante y guarda el id que devuelve:

~~~bash
curl -i -X POST http://localhost:8080/api/vacantes
~~~

En Thunder Client crea una solicitud POST, añade el header Content-Type: application/json y usa este cuerpo:

~~~json
{
  "titulo": "Backend Junior",
  "empresa": "Colegio",
  "descripcion": "Construir APIs REST"
}
~~~

5. Detén y vuelve a arrancar la aplicación.
6. Consulta de nuevo el listado.

**Resultado esperado:** la vacante creada desaparece. Ese es el problema que resolveremos. Si todavía no puedes ejecutar la API, no añadas JPA: primero corrige el arranque y registra el mensaje de error.

## Etapa 1 — añadir las dependencias

Abre pom.xml. Dentro de dependencies agrega exactamente estas tres dependencias. No borres spring-boot-starter-web ni DevTools.

~~~xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-jpa</artifactId>
</dependency>

<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-validation</artifactId>
</dependency>

<dependency>
    <groupId>com.h2database</groupId>
    <artifactId>h2</artifactId>
    <scope>runtime</scope>
</dependency>
~~~

Ejecuta:

~~~bash
mvn clean package
~~~

**Punto de control 1:** Maven termina en BUILD SUCCESS. Todavía no esperes que haya tablas: solo descargamos las herramientas.

Si aparece Could not find artifact, revisa conexión y vuelve a ejecutar Maven. Si aparece Malformed POM, revisa que cada dependency tenga cierre y esté dentro de dependencies.

## Etapa 2 — configurar H2 y JPA

Abre src/main/resources/application.properties y agrega:

~~~properties
spring.datasource.url=jdbc:h2:mem:vacantesdb
spring.datasource.driver-class-name=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=
spring.jpa.hibernate.ddl-auto=create-drop
spring.jpa.open-in-view=false
spring.h2.console.enabled=true
spring.h2.console.path=/h2-console
~~~

Qué significa cada decisión:

- url: nombre de la base temporal;
- ddl-auto=create-drop: JPA crea y elimina tablas automáticamente;
- open-in-view=false: evita ocultar consultas dentro de la capa web;
- h2.console.enabled: habilita una pantalla para observar la base.

Arranca la aplicación y comprueba que no aparezca un error de datasource.

**Punto de control 2:** la aplicación inicia aunque todavía no exista un Repository. Si Spring indica que no puede encontrar un driver, revisa la dependencia H2 y vuelve al punto de control 1.

## Etapa 3 — convertir Vacante en entidad

Abre src/main/java/com/curso/vacantes/model/Vacante.java. Conserva los campos id, titulo, empresa y descripcion, pero cambia la clase para que JPA pueda representarla en una tabla:

~~~java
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
        // Constructor que necesita JPA.
    }

    public Vacante(String titulo, String empresa, String descripcion) {
        this.titulo = titulo;
        this.empresa = empresa;
        this.descripcion = descripcion;
    }
}
~~~

Importa las anotaciones desde jakarta.persistence. Mantén getters y setters. No pongas aquí NotBlank: esas reglas pertenecen al DTO que recibe HTTP.

**Punto de control 3:** mvn clean package funciona y la aplicación arranca. Todavía no has reemplazado la lista; el cambio importante es que ahora existe un modelo que JPA puede guardar.

## Etapa 4 — crear el Repository

Crea la carpeta repository y el archivo src/main/java/com/curso/vacantes/repository/VacanteRepository.java:

~~~java
package com.curso.vacantes.repository;

import com.curso.vacantes.model.Vacante;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VacanteRepository extends JpaRepository<Vacante, Long> {
}
~~~

No escribas findAll, findById, save ni delete. Spring Data los ofrece porque extendemos JpaRepository<Vacante, Long>: la entidad es Vacante y su id es Long.

**Punto de control 4:** al arrancar, el log debe mostrar que Spring creó un repositorio para Vacante. Si aparece Not a managed type, revisa Entity y que el paquete esté debajo de com.curso.vacantes.

## Etapa 5 — cambiar el Service, no el contrato HTTP

En VacanteService reemplaza la List<Vacante> por una dependencia:

~~~java
private final VacanteRepository vacanteRepository;

public VacanteService(VacanteRepository vacanteRepository) {
    this.vacanteRepository = vacanteRepository;
}
~~~

Las operaciones esenciales deben quedar conceptualmente así:

~~~java
public List<VacanteResponse> listar() {
    return vacanteRepository.findAll().stream()
            .map(this::toResponse)
            .toList();
}

private Vacante buscarEntidad(Long id) {
    return vacanteRepository.findById(id)
            .orElseThrow(() -> new VacanteNoEncontradaException(id));
}

public VacanteResponse crear(VacanteRequest request) {
    Vacante vacante = new Vacante(
            request.getTitulo(),
            request.getEmpresa(),
            request.getDescripcion()
    );
    return toResponse(vacanteRepository.save(vacante));
}
~~~

Después adapta actualizar y eliminar usando buscarEntidad. No uses new VacanteRepository(): las interfaces de Spring las crea el contenedor y se inyectan por constructor.

**Punto de control 5:** el Controller conserva las mismas rutas y ahora un POST devuelve un id generado por la base. Si recibes NullPointerException, revisa la inyección del constructor; si recibes Table VACANTES not found, revisa la entidad y ddl-auto.

## Etapa 6 — cargar datos iniciales

Para que un GET sea útil al comenzar, crea src/main/java/com/curso/vacantes/config/DataInitializer.java como un CommandLineRunner:

~~~java
@Component
public class DataInitializer implements CommandLineRunner {

    private final VacanteRepository vacanteRepository;

    public DataInitializer(VacanteRepository vacanteRepository) {
        this.vacanteRepository = vacanteRepository;
    }

    @Override
    public void run(String... args) {
        if (vacanteRepository.count() == 0) {
            vacanteRepository.saveAll(List.of(
                    new Vacante("Desarrollador Java Junior", "Tech Colombia",
                            "Apoyar el desarrollo de APIs con Spring Boot"),
                    new Vacante("Practicante de desarrollo", "Software Escolar",
                            "Aprender y colaborar con el equipo de producto")
            ));
        }
    }
}
~~~

**Punto de control 6:** un GET inmediatamente después de arrancar devuelve dos vacantes. Reiniciar vuelve a cargar dos filas; crear una tercera y consultarla sin reiniciar demuestra que la fila está en H2.

## Etapa 7 — introducir el manejo global de errores

Esta etapa es nueva en la clase 5. En la clase 4 se vieron las verificaciones,
los estados HTTP y los códigos que devuelve la API, pero todavía no se creó un
gestor global. Por eso aquí no debes asumir que conoces @RestControllerAdvice.

### 7.1 Reproducir el problema antes de corregirlo

Desde Thunder Client consulta GET /api/vacantes/999 y provoca un POST con titulo vacío.
Anota el estado y el cuerpo que recibes. La pregunta no es “¿cómo lo arreglo?”
sino “¿qué información necesita el cliente para entenderlo?”.

### 7.2 Crear una excepción de dominio

Crea exception/VacanteNoEncontradaException.java:

~~~java
public class VacanteNoEncontradaException extends RuntimeException {

    public VacanteNoEncontradaException(Long id) {
        super("No existe una vacante con id " + id);
    }
}
~~~

En el Service, buscarEntidad debe lanzarla cuando findById no encuentra datos.
El Service detecta el problema, pero todavía no decide la respuesta HTTP.

### 7.3 Crear el cuerpo de error

Crea exception/ApiError.java con timestamp, status, error, message, path y
fields. Agrega constructor y getters. Jackson convertirá esos getters en JSON.
fields será un mapa vacío para errores de recurso y tendrá errores por campo
para una validación.

### 7.4 Crear el gestor global

Crea exception/GlobalExceptionHandler.java:

~~~java
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(VacanteNoEncontradaException.class)
    public ResponseEntity<ApiError> manejarNoEncontrada(
            VacanteNoEncontradaException exception,
            HttpServletRequest request) {
        return respuesta(HttpStatus.NOT_FOUND, exception.getMessage(), request,
                Map.of());
    }
}
~~~

La anotación @RestControllerAdvice permite escuchar excepciones lanzadas por
cualquier Controller. @ExceptionHandler selecciona qué método responde a un
tipo concreto. Completa el método privado respuesta para construir un ApiError
y devolver ResponseEntity.status(status).body(body).

### 7.5 Convertir los errores de validación

Agrega un segundo método para MethodArgumentNotValidException. Recorre los
errores de campo y construye un mapa:

~~~java
Map<String, String> fields = new LinkedHashMap<>();
exception.getBindingResult().getFieldErrors().forEach(error ->
        fields.putIfAbsent(error.getField(), error.getDefaultMessage())
);
~~~

Ese método debe responder 400 Bad Request con el mensaje general “Hay campos
inválidos en la petición”. Haz primero la prueba con un solo campo vacío y
después con dos campos inválidos para comprobar que ambos aparecen.

### 7.6 Comprobar el contrato de errores

El JSON esperado para un id inexistente se parece a:

~~~json
{
  "status": 404,
  "error": "Not Found",
  "message": "No existe una vacante con id 999",
  "path": "/api/vacantes/999",
  "fields": {}
}
~~~

El JSON esperado para validación tiene status 400 y, por ejemplo, fields.titulo.
El timestamp puede cambiar en cada petición y no debe compararse como texto
exacto.

**Punto de control 7:** un recurso inexistente produce 404, una entrada inválida
produce 400, ambos tienen el mismo formato general y un error no previsto no se
disfraza como 404.

La migración cambia el almacenamiento y agrega una traducción uniforme de
errores, pero no cambia las rutas. El Controller final debe seguir usando
VacanteRequest, VacanteResponse y Valid:

~~~java
@PostMapping
public ResponseEntity<VacanteResponse> crear(
        @Valid @RequestBody VacanteRequest request) {
    VacanteResponse response = vacanteService.crear(request);
    URI location = ServletUriComponentsBuilder
            .fromCurrentRequest()
            .path("/{id}")
            .buildAndExpand(response.getId())
            .toUri();
    return ResponseEntity.created(location).body(response);
}
~~~

Comprueba que el nuevo GlobalExceptionHandler transforma un id inexistente en
404, un título vacío en 400 con fields.titulo y que un error no previsto no se
convierte en un 404 inventado.

## Etapa 8 — observar la base con la consola H2

1. Arranca la aplicación.
2. Abre http://localhost:8080/h2-console.
3. Escribe jdbc:h2:mem:vacantesdb en JDBC URL.
4. Usa usuario sa y contraseña vacía.
5. Pulsa Connect.
6. Ejecuta:

~~~sql
SELECT * FROM VACANTES;
~~~

Relaciona lo observado con Java:

| Java | SQL/H2 |
| --- | --- |
| Entity Vacante | tabla VACANTES |
| Id | columna identificadora |
| repository.save(...) | INSERT o UPDATE |
| repository.findAll() | SELECT |
| repository.delete(...) | DELETE |

No edites la base desde la consola para arreglar una prueba. La consola es para observar y formular hipótesis.

## Pruebas de aceptación

Abre requests.http en Visual Studio Code y ejecuta cada solicitud desde Thunder Client. También puedes crear las solicitudes manualmente con la tabla siguiente:

| # | Petición | Resultado esperado |
| --- | --- | --- |
| 1 | GET /api/vacantes | 200, dos filas iniciales |
| 2 | GET /api/vacantes/1 | 200, id 1 |
| 3 | POST válido | 201, id generado y header Location |
| 4 | GET del id creado | 200, mismos datos enviados |
| 5 | POST con titulo vacío | 400, error por campo |
| 6 | GET /api/vacantes/999 | 404, ApiError |
| 7 | PUT de id existente | 200, datos actualizados |
| 8 | DELETE de id existente | 204, cuerpo vacío |
| 9 | GET del id eliminado | 404 |
| 10 | Reiniciar y listar | vuelven las dos filas semilla |

La prueba más importante es la número 4: demuestra que el POST no solo respondió JSON, sino que el Repository guardó una fila que luego puede leerse.

## Código final: mapa de responsabilidades

~~~text
controller/VacanteController.java
  rutas, @Valid, ResponseEntity y Location

dto/VacanteRequest.java
  entrada HTTP y reglas @NotBlank/@Size

dto/VacanteResponse.java
  salida pública sin exponer la entidad

service/VacanteService.java
  casos de uso y conversión DTO <-> entidad

repository/VacanteRepository.java
  acceso CRUD generado por Spring Data

model/Vacante.java
  entidad JPA y columnas

exception/
  errores conocidos y respuestas JSON uniformes

config/DataInitializer.java
  datos de ejemplo al arrancar
~~~

## Errores frecuentes y procedimiento de diagnóstico

| Síntoma | Primera pregunta | Archivo a revisar |
| --- | --- | --- |
| Not a managed type | ¿La clase tiene Entity? | model/Vacante.java |
| No qualifying bean of type VacanteRepository | ¿Extiende JpaRepository y está bajo el paquete principal? | repository/VacanteRepository.java |
| Table VACANTES not found | ¿JPA creó el esquema? | application.properties |
| POST devuelve 400 siempre | ¿El JSON cumple las reglas del DTO? | dto/VacanteRequest.java |
| El id creado es null | ¿Se devolvió la entidad después de save? | VacanteService.java |
| La fila no aparece tras reiniciar | ¿La URL usa mem:? | application.properties |
| 404 para todas las rutas | ¿La app está en el puerto correcto? | Thunder Client y server.port |

Antes de cambiar tres archivos, escribe: síntoma, hipótesis, prueba mínima y resultado.

## Prompt de IA por etapas

El prompt completo está en docs/PROMPT-TUTOR-IA-CLASE-5.md. La regla principal es que la IA no puede saltar de tu error a diez archivos modificados. Debe trabajar en una sola etapa y un solo archivo a la vez.

En cada consulta pega únicamente:

~~~text
Etapa:
Punto de control que ya pasó:
Síntoma exacto:
Comando o petición ejecutada:
Resultado recibido:
Mi hipótesis:
Archivo que estoy revisando:
~~~

No compartas contraseñas, tokens ni datos personales. No conserves una solución que no puedas explicar con tus propias palabras.

## Entrega final

La actividad termina cuando:

- mvn clean package termina correctamente;
- la API inicia sin instalar una base externa;
- el Controller conserva las rutas de la clase 4;
- el Service usa VacanteRepository, no una List;
- Vacante tiene Entity, Id y generación de id;
- hay DTO, validación y manejador global de errores;
- el POST devuelve 201 y Location;
- un id inexistente devuelve 404;
- una entrada inválida devuelve 400;
- DELETE devuelve 204;
- puedes demostrar en H2 la fila creada y explicar el resultado después de un reinicio.

## Material adicional

- Guía completa preservada de clase 4: docs/GUIA-ESTUDIANTE-CLASE-4-COMPLETA.md
- Guía de clase 4 distribuida originalmente: docs/GUIA-ESTUDIANTE-CLASE-4.md
- Prompt tutor de clase 5: docs/PROMPT-TUTOR-IA-CLASE-5.md
- Solicitudes listas para Thunder Client: requests.http
- Guía histórica de clase 3: docs/GUIA-ESTUDIANTE-CLASE-3.md
