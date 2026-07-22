# Spring Boot - plantilla mínima de la clase 3

Proyecto inicial para la sesión **De una petición HTTP a una aplicación por
capas**. Está pensado para principiantes que regresan después de una pausa y se
completa paso a paso con la guía de la clase.

## Qué trae preparado

- Spring Boot 3.3.5, Java 17 y Maven.
- Aplicación principal lista para ejecutar.
- Modelo pequeño `Categoria`.
- Un saludo que devuelve JSON, pero todavía no procesa `nombre`.
- Métodos de categoría sin exponer como endpoints todavía.
- Peticiones ordenadas por momento de la clase en `requests.http`.
- Guía estudiantil editable y en PDF dentro de `docs/`.

La plantilla **no** incluye CRUD, DTO, repositorio, JPA, validación, excepciones
globales ni seguridad. Esos temas pertenecen a las clases siguientes.

## Requisitos

- JDK 17 o superior.
- Maven instalado o el Maven incluido en NetBeans/IntelliJ.

## Ejecutar

En NetBeans, abre el proyecto Maven y ejecuta `VacantesApplication`.

Desde una terminal con Maven:

```bash
mvn spring-boot:run
```

La aplicación queda disponible en `http://localhost:8080`.

## Punto de partida verificable

Al iniciar el proyecto funciona esta petición:

```http
GET http://localhost:8080/api/saludo
```

Devuelve un JSON con un mensaje marcado como `TODO` y la hora. Esa respuesta
confirma que Spring Boot inicia y que Jackson serializa un objeto Java.

`GET /api/categorias/7` y `POST /api/categorias` deben responder 404 al inicio.
No es un defecto: los estudiantes los habilitan durante la práctica.

## Orden de trabajo

1. Completar `SaludoController` con `@RequestParam`.
2. Convertir `buscarPorId` en un endpoint con `@PathVariable`.
3. Convertir `recibir` en un endpoint con `@RequestBody`.
4. Crear `CategoriaService`.
5. Inyectar el servicio mediante el constructor y mover allí la normalización.
6. Ejecutar y registrar las pruebas de `requests.http`.

Consulta [la guía completa](docs/GUIA-ESTUDIANTE-CLASE-3.md) antes de avanzar.
