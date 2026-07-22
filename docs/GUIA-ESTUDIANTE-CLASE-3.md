# Clase 3 - De una petición HTTP a una aplicación por capas

**Duración:** 3 horas  
**Proyecto:** Bolsa de empleo escolar  
**Producto de hoy:** proyecto ejecutándose, tres formas de recibir datos y una regla ubicada en el servicio.

## Lo que debes poder hacer al terminar

1. Ejecutar el proyecto y reconocer `pom.xml`, la clase principal y los paquetes.
2. Elegir entre `@RequestParam`, `@PathVariable` y `@RequestBody` según el tipo de dato.
3. Explicar el recorrido **cliente -> controller -> service -> respuesta JSON**.
4. Inyectar un servicio mediante el constructor, sin usar `new` dentro del controller.
5. Probar un caso correcto y un caso incorrecto de cada endpoint trabajado.

## Reglas de trabajo

- Sigue las partes en orden. No avances si la comprobación de la parte actual falla.
- En cada prueba registra: petición, estado HTTP y cuerpo recibido.
- Durante el diagnóstico no uses IA. Cuando se habilite, úsala para recibir preguntas o revisar tu razonamiento, no para copiar una solución completa.
- Si aparece un error, anota primero qué esperabas y cuál crees que es la causa.

---

## Parte 1 - Reactivación y diagnóstico (0-35 min)

### 1.1 Predice antes de ejecutar - 10 min

Sin abrir el código, observa la respuesta JSON proyectada por el docente y responde:

1. ¿Qué programa envió la petición?
2. ¿Qué ruta recibió Spring Boot?
3. ¿Qué método Java pudo atenderla?
4. ¿Quién convirtió el objeto Java en JSON?

No se califica la memoria. El objetivo es reconstruir el recorrido.

### 1.2 Completa el saludo - 20 min

Localiza el controller de práctica y completa un endpoint con este contrato:

| Elemento | Valor esperado |
|---|---|
| Método | `GET` |
| Ruta | `/api/saludo` |
| Entrada | parámetro opcional `nombre` en el query string |
| Ejemplo | `/api/saludo?nombre=Ana` |
| Salida | objeto JSON con `mensaje` y `hora` |

Antes de ejecutar, escribe cómo crees que se verá el JSON.

### 1.3 Comprueba - 5 min

Prueba estas dos peticiones:

```http
GET http://localhost:8080/api/saludo?nombre=Ana
GET http://localhost:8080/api/saludo
```

**Listo cuando:** la aplicación inicia, el nombre cambia la respuesta y ambas peticiones devuelven JSON válido. Si no se envía nombre, define un valor por defecto claro.

---

## Parte 2 - Comprender el proyecto (35-75 min)

### 2.1 Corrección razonada - 20 min

Compara tu solución con la explicación del docente. Marca en tu código:

- la anotación que define la ruta;
- el lugar donde entra `nombre`;
- el objeto que existe en memoria;
- el punto en el que Spring escribe JSON en la respuesta.

Corrige solo después de poder explicar el cambio.

### 2.2 Mapa del proyecto - 20 min

Encuentra y completa la tabla:

| Pieza | Archivo o paquete en mi proyecto | Para qué sirve |
|---|---|---|
| Dependencias | `pom.xml` | Librerías y construcción Maven |
| Arranque | __________________ | Inicia Spring Boot |
| Controller | __________________ | Recibe HTTP y devuelve una respuesta |
| Service | __________________ | Aplica reglas y coordina el trabajo |
| Configuración | __________________ | Puerto y propiedades |

En los logs, identifica el puerto y el mensaje que confirma que la aplicación arrancó.

**Listo cuando:** puedes señalar cada pieza sin buscarla por ensayo y error.

---

## Parte 3 - ¿Dónde viaja el dato? (75-105 min)

### 3.1 Tarjeta de decisión

| Situación | Elección | Ejemplo |
|---|---|---|
| Identifica un recurso concreto | `@PathVariable` | `GET /api/categorias/7` |
| Filtra o modifica una consulta | `@RequestParam` | `GET /api/categorias?nombre=tec` |
| Envía una representación completa | `@RequestBody` | `POST /api/categorias` con JSON |

### 3.2 Decide y justifica - 10 min

Para cada caso escribe **path**, **query** o **body** y una razón:

1. Buscar la categoría con id 4.
2. Filtrar vacantes por empresa, de forma opcional.
3. Crear una categoría con nombre y descripción.
4. Consultar la vacante 18.
5. Buscar vacantes por palabra contenida en el título.
6. Actualizar los datos completos de una vacante.

### 3.3 Implementa tres contrastes - 20 min

Trabaja con estos contratos, uno a la vez:

```http
GET  /api/saludo?nombre=Ana
GET  /api/categorias/7
POST /api/categorias
Content-Type: application/json

{
  "nombre": "Tecnología"
}
```

Después de cada endpoint:

1. ejecuta una petición válida;
2. cambia o elimina el dato de entrada;
3. observa qué ocurre;
4. registra estado y cuerpo.

**Listo cuando:** puedes explicar por qué cada dato está en ese lugar. Todavía no necesitas construir el CRUD completo.

---

## Pausa técnica (105-115 min)

Antes de salir a pausa:

- guarda todos los archivos;
- confirma que el proyecto compila;
- conserva al menos una petición funcionando;
- anota cualquier error pendiente con su mensaje exacto.

---

## Parte 4 - Separar Controller y Service (115-145 min)

### 4.1 Detecta la regla

La categoría debe guardarse con el nombre sin espacios externos y con un formato consistente. Esa transformación es una **regla de negocio**; no debe quedar dentro del controller.

### 4.2 Crea el servicio

1. Crea el paquete `service` si todavía no existe.
2. Crea `CategoriaService` y anótalo como servicio de Spring.
3. Mueve al servicio la normalización del nombre.
4. Declara el servicio como campo `private final` del controller.
5. Recíbelo en el constructor.
6. Llama al servicio desde el endpoint.

Estructura esperada, sin solución de la regla:

```java
@Service
public class CategoriaService {
    public Categoria procesar(Categoria categoria) {
        // TODO: aplicar aquí la regla acordada
        return categoria;
    }
}
```

```java
private final CategoriaService service;

public CategoriaController(CategoriaService service) {
    this.service = service;
}
```

### 4.3 Comprueba la separación

- El controller **no** contiene la regla.
- El controller **no** usa `new CategoriaService()`.
- La respuesta conserva el comportamiento esperado.
- Puedes explicar quién crea y entrega el servicio.

Frase clave: **el controller traduce HTTP; el service decide; el repository persiste.** Hoy trabajamos las dos primeras responsabilidades.

---

## Parte 5 - Práctica integrada (145-170 min)

Implementa y prueba estos dos endpoints:

### A. Consultar una categoría

```http
GET /api/categorias/{id}
```

- El id debe recibirse desde la ruta.
- La respuesta debe mostrar el id solicitado y un nombre de ejemplo.
- Prueba con los ids `1` y `99` y registra qué sucede.

### B. Recibir una categoría

```http
POST /api/categorias
Content-Type: application/json

{
  "nombre": "  TECNOLOGÍA  "
}
```

- El JSON debe convertirse en un objeto Java.
- El controller debe delegar la normalización al service.
- La respuesta debe permitir comprobar la regla aplicada.

### Evidencia que debes mostrar

| Prueba | Entrada | Estado observado | Cuerpo o resultado |
|---|---|---|---|
| GET por id | | | |
| POST válido | | | |
| POST con nombre problemático | | | |

**Listo cuando:** los endpoints funcionan y puedes narrar el recorrido de una petición sin leer el código.

---

## Parte 6 - Cierre individual (170-180 min)

Entrega tu ticket de salida sin ayuda:

1. Dibuja el recorrido de `GET /api/categorias/4`.
2. Escribe una responsabilidad del controller.
3. Escribe una responsabilidad del service.
4. Explica cuándo usarías `@RequestParam`, `@PathVariable` y `@RequestBody`.
5. Marca tu confianza: **verde** (puedo explicarlo), **amarillo** (funciona, pero necesito practicar) o **rojo** (necesito acompañamiento).

## Entrega mínima de la clase

- Proyecto que inicia sin errores.
- `GET /api/saludo?nombre=...` funcionando.
- Un GET con `@PathVariable`.
- Un POST con `@RequestBody`.
- `CategoriaService` inyectado por constructor.
- Tabla con tres pruebas manuales.
- Ticket de salida.

## Trabajo independiente

Agrega un filtro opcional:

```http
GET /api/categorias?nombre=tec
```

Registra tres pruebas: sin filtro, con coincidencia y sin coincidencia. Para cada una escribe la entrada, el estado esperado y el cuerpo esperado antes de ejecutar.

## Ayuda rápida

| Problema | Qué revisar primero |
|---|---|
| 404 | Método HTTP, ruta exacta y `@RequestMapping` de clase |
| Spring no encuentra el controller | Que el paquete esté debajo del paquete de la clase principal |
| Puerto 8080 ocupado | Detener la ejecución anterior o usar temporalmente otro puerto |
| El parámetro llega como `null` | Nombre HTTP, anotación y ubicación del dato |
| Spring no puede crear el service | `@Service`, constructor y paquete escaneado |
| El POST no interpreta el JSON | `Content-Type`, JSON válido y `@RequestBody` |

## Uso permitido de IA

Cuando el docente lo indique, puedes usar este prompt:

> No me des código todavía. Hazme una pregunta a la vez para comprobar si entiendo cuándo usar `@PathVariable`, `@RequestParam` y `@RequestBody`. Después de cada respuesta, corrígeme con un ejemplo distinto.

Debes poder resolver después un caso nuevo y explicar con tus palabras cualquier cambio que conserves.

