# Clase 4: API REST de vacantes, validación y manejo de errores

Esta es la guía completa de trabajo para la clase 4. Partimos de una API de
vacantes que funciona en memoria, pero que está incompleta a propósito. La meta
no es copiar un CRUD terminado: es observar sus respuestas con Postman y
mejorar, una por una, las decisiones de arquitectura, contrato HTTP,
validación y manejo de errores.

La guía histórica de la clase anterior se conserva en
[`docs/GUIA-ESTUDIANTE-CLASE-3.md`](docs/GUIA-ESTUDIANTE-CLASE-3.md).

## Objetivos de aprendizaje

Al terminar podrás:

- explicar el recorrido `Controller → Service → Model`;
- probar un contrato REST con Postman antes y después de modificarlo;
- diferenciar el modelo interno de los DTO que cruzan la API;
- devolver estados HTTP coherentes: `200`, `201`, `204`, `400` y `404`;
- validar datos de entrada con Bean Validation;
- convertir errores Java en respuestas JSON predecibles;
- usar una IA como tutora sin delegarle el razonamiento ni el CRUD completo.

## Requisitos

- JDK 17 o superior;
- Maven 3.8 o superior, o el Maven integrado en NetBeans/IntelliJ;
- Postman o `curl`;
- puerto `8080` disponible.

El proyecto usa Spring Boot 3.3.5 y no necesita base de datos. Las vacantes se
guardan en memoria y se reinician al detener la aplicación.

## Ejecutar el proyecto

Desde NetBeans abre la carpeta como proyecto Maven y ejecuta
`VacantesApplication`.

Desde terminal:

```bash
mvn clean package
mvn spring-boot:run
```

La API queda en `http://localhost:8080/api/vacantes`.

Comprueba el arranque:

```bash
curl -i http://localhost:8080/api/vacantes
```

Debes recibir `200 OK` y una lista JSON con dos vacantes iniciales.

## Arquitectura inicial: Controller-Service-Model

```text
Petición HTTP
    ↓
VacanteController   interpreta URL, verbo y cuerpo JSON
    ↓
VacanteService      aplica el caso de uso y guarda en memoria
    ↓
Vacante             representa los datos del dominio
    ↓
Respuesta JSON
```

### Controller

`VacanteController` expone `/api/vacantes`, recibe `@PathVariable` y
`@RequestBody`, y delega el trabajo. Un controlador no debería administrar la
lista ni decidir cómo buscar una vacante.

### Service

`VacanteService` contiene el CRUD y la lista en memoria. Centraliza la
secuencia de identificadores y el comportamiento cuando un recurso no existe.

### Model

`Vacante` contiene inicialmente `id`, `titulo`, `empresa` y `descripcion`.
Al comienzo también se usa directamente como cuerpo HTTP; durante la clase
separaremos esa responsabilidad con DTO.

## Contrato inicial

| Operación | Método y ruta | Respuesta inicial |
| --- | --- | --- |
| Listar | `GET /api/vacantes` | `200` y lista |
| Buscar | `GET /api/vacantes/{id}` | `200` si existe; `500` si no existe |
| Crear | `POST /api/vacantes` | `200` y objeto creado |
| Actualizar | `PUT /api/vacantes/{id}` | `200` y objeto actualizado |
| Eliminar | `DELETE /api/vacantes/{id}` | `200` sin cuerpo |

Estos resultados no representan el contrato final. Son evidencia para
discutir qué debería comunicar la API.

## Comportamiento incompleto intencional

La plantilla inicial:

- no contiene paquetes ni clases `dto`;
- no incluye `spring-boot-starter-validation`;
- no usa `@Valid`, `@NotBlank` ni `@Size`;
- no contiene `GlobalExceptionHandler` ni `@RestControllerAdvice`;
- devuelve `200` al crear y eliminar;
- permite crear títulos o empresas vacíos;
- expone `Vacante` directamente como entrada y salida;
- convierte un identificador inexistente en `500 Internal Server Error`.

No corrijas todo de una vez. Primero reproduce cada comportamiento y guarda la
evidencia en Postman.

## Preparar Postman

Puedes importar
[`postman/Vacantes-Clase-4.postman_collection.json`](postman/Vacantes-Clase-4.postman_collection.json)
o crear las peticiones manualmente. También están disponibles en
[`requests.http`](requests.http).

Usa la variable:

```text
baseUrl = http://localhost:8080
```

Para cada prueba registra:

1. método y URL;
2. JSON enviado;
3. estado HTTP recibido;
4. JSON de respuesta;
5. si coincide o no con el contrato deseado.

Un cuerpo válido para crear:

```json
{
  "titulo": "Desarrollador Backend Junior",
  "empresa": "Código Escolar",
  "descripcion": "Construir y probar endpoints REST"
}
```

Un cuerpo inválido para observar la ausencia de validación:

```json
{
  "titulo": "",
  "empresa": "",
  "descripcion": "x"
}
```

## Etapa 0: línea base

Antes de editar:

1. ejecuta las peticiones de listar y buscar por id;
2. crea una vacante válida y anota que responde `200`;
3. crea una vacante inválida y comprueba que es aceptada;
4. consulta `/api/vacantes/999` y observa el `500`;
5. elimina una vacante y anota que responde `200`.

Pregunta de control: ¿qué comportamientos son técnicamente posibles, pero
comunican mal el resultado al cliente?

## Etapa 1: contrato y estados HTTP

Define primero el resultado esperado:

| Caso | Estado final esperado |
| --- | --- |
| Listado o consulta exitosa | `200 OK` |
| Recurso creado | `201 Created` |
| Actualización exitosa | `200 OK` |
| Eliminación exitosa | `204 No Content` |
| Datos inválidos | `400 Bad Request` |
| Identificador inexistente | `404 Not Found` |

Luego modifica el controlador con `ResponseEntity` para hacer explícito el
estado. En creación, considera incluir el objeto creado y, como reto, el
encabezado `Location`. En eliminación, `204` no debe llevar cuerpo.

No avances hasta poder explicar por qué `201` aporta más información que `200`
y por qué una respuesta `204` debe estar vacía.

## Etapa 2: DTO de entrada y salida

Problema actual: el cliente puede enviar `id`, aunque el servidor es quien lo
genera, y cualquier cambio en `Vacante` cambia el contrato público.

Crea un paquete `dto` y diseña:

- `VacanteRequest`: campos que el cliente puede enviar;
- `VacanteResponse`: campos que la API decide exponer.

Después:

1. recibe `VacanteRequest` en POST y PUT;
2. convierte el DTO de entrada en datos para el servicio;
3. devuelve `VacanteResponse`;
4. comprueba que un `id` enviado por el cliente no controla el identificador
   generado.

Pregunta de control: ¿qué gana el proyecto si el contrato HTTP y el modelo no
son la misma clase?

## Etapa 3: validación

Agrega la dependencia durante la clase, no antes:

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-validation</artifactId>
</dependency>
```

En el DTO de entrada aplica reglas como:

- `@NotBlank` para `titulo` y `empresa`;
- `@Size` para limitar longitudes y exigir una descripción útil;
- `@Valid` en el parámetro `@RequestBody` del controlador.

Repite el POST inválido. Debe cambiar de “aceptado” a `400 Bad Request`.

Comprueba también:

- espacios en blanco;
- un título demasiado corto o largo;
- una descripción fuera del rango;
- un cuerpo válido que todavía se acepte.

No pongas validaciones de entrada directamente en el controlador: las reglas
deben quedar declaradas en el DTO.

## Etapa 4: errores consistentes

El `500` inicial para el id `999` es incorrecto: el servidor funciona, pero el
recurso solicitado no existe.

1. crea una excepción específica, por ejemplo
   `VacanteNoEncontradaException`;
2. lánzala desde el service;
3. crea un `GlobalExceptionHandler` con `@RestControllerAdvice`;
4. transforma esa excepción en `404 Not Found`;
5. transforma los errores de validación en `400 Bad Request`;
6. devuelve un JSON estable con datos como `timestamp`, `status`, `error`,
   `message`, `path` y, para validación, errores por campo.

El handler no debe ocultar errores inesperados como si todos fueran `404`.

Pregunta de control: ¿qué capa detecta el problema y qué capa decide cómo se
representa en HTTP?

## Pruebas esperadas al finalizar

Reinicia la aplicación para recuperar los datos iniciales y ejecuta:

| # | Prueba | Resultado esperado |
| --- | --- | --- |
| 1 | `GET /api/vacantes` | `200`, lista con dos elementos |
| 2 | `GET /api/vacantes/1` | `200`, vacante con id 1 |
| 3 | `GET /api/vacantes/999` | `404`, JSON de error |
| 4 | POST válido | `201`, id generado por servidor |
| 5 | POST con título vacío | `400`, error del campo `titulo` |
| 6 | POST con empresa en blanco | `400`, error del campo `empresa` |
| 7 | PUT válido sobre id existente | `200`, datos actualizados |
| 8 | PUT sobre id inexistente | `404`, JSON de error |
| 9 | DELETE existente | `204`, cuerpo vacío |
| 10 | DELETE inexistente | `404`, JSON de error |

Además:

```bash
mvn clean package
```

debe terminar con `BUILD SUCCESS`.

## Uso responsable del prompt de IA

El prompt tutor está en
[`docs/PROMPT-TUTOR-IA-CLASE-4.md`](docs/PROMPT-TUTOR-IA-CLASE-4.md).
Pégalo al iniciar una conversación con la IA y añade:

- la etapa en la que estás;
- el código mínimo relacionado;
- la petición de Postman;
- estado y cuerpo recibidos;
- lo que esperabas y tu hipótesis.

La IA debe trabajar en niveles:

1. hacer preguntas para comprobar tu comprensión;
2. dar una pista conceptual;
3. señalar archivo o anotación relevante;
4. mostrar un fragmento pequeño solo después de que expliques tu intento;
5. revisar tu solución sin generar el CRUD completo.

No pegues contraseñas, tokens ni datos personales. No aceptes código que no
puedas explicar línea por línea.

### Registro breve de uso de IA

Después de cada consulta anota:

```text
Problema:
Mi hipótesis:
Pregunta que hice:
Pista recibida:
Cambio que realicé:
Prueba que demuestra el resultado:
Qué puedo explicar ahora:
```

## Criterios de finalización

La actividad está completa cuando:

- puedes narrar el recorrido de una petición por las tres capas;
- el modelo no se usa directamente como contrato HTTP;
- los estados coinciden con la tabla final;
- las entradas inválidas producen `400`;
- los ids inexistentes producen `404`;
- el error tiene una estructura JSON estable;
- las diez pruebas esperadas están registradas;
- puedes explicar cada cambio sugerido por la IA.

## Material del repositorio

- `src/main/java`: plantilla inicial de la API.
- `requests.http`: peticiones rápidas.
- `postman/`: colección importable.
- `docs/GUIA-ESTUDIANTE-CLASE-4.md`: copia de consulta de la guía de clase 4.
- `docs/PROMPT-TUTOR-IA-CLASE-4.md`: prompt socrático.
- `docs/GUIA-ESTUDIANTE-CLASE-3.md` y PDF: material histórico preservado.
