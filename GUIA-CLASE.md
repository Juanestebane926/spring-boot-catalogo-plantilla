# Guía de la clase: tu primera API con JSON y capas

¡Bienvenido/a! En esta clase vas a transformar lo que ya sabés (devolver texto
desde una URL) en algo mucho más potente: una **API que devuelve JSON** y que
está organizada en **capas**, como las aplicaciones de verdad.

Este proyecto es tu plantilla de trabajo. Tiene varios huecos marcados con
`// TODO` que vas a ir completando durante la clase. **No estás solo/a**: en cada
archivo, el primer método ya viene resuelto como ejemplo, y cada `// TODO` trae
una pista para que sepas por dónde ir.

## Qué vas a lograr hoy

1. Devolver **JSON** desde tus endpoints (un objeto, ya no un simple texto).
2. Usar **`ResponseEntity`** para controlar el **código de estado** de la
   respuesta: 200 (OK), 201 (creado), 204 (sin contenido), 404 (no encontrado).
3. Entender por qué una aplicación se organiza en **capas**.
4. **Probar tus endpoints** y comprobar que funcionan.

## La idea más importante: las capas

Antes de tocar código, quedate con esta imagen. Cuando llega una petición, viaja
así por la aplicación:

```
Cliente (manda/recibe JSON)
      │
      ▼
Controller   ← recibe la petición HTTP y arma la respuesta. No tiene lógica.
      │
      ▼
Service      ← la lógica: el "cerebro" que coordina todo.
      │
      ▼
Repository   ← guarda y recupera los datos (hoy en memoria; más adelante, una base de datos).
```

¿Por qué separar así? Porque **cada capa tiene una sola responsabilidad**. Eso
hace que el código sea más fácil de entender, de probar y de cambiar. El día de
mañana, cuando conectemos una base de datos real, solo va a cambiar el
Repository: el resto ni se entera. Eso es lo que buscamos.

## Cómo está organizado el proyecto

| Archivo | Capa | Qué hace |
|---------|------|----------|
| `model/Product.java` | Modelo | El "molde" de los datos (un producto). **Ya está listo.** |
| `repository/ProductRepository.java` | Repository | Guarda y recupera productos. |
| `service/ProductService.java` | Service | La lógica de negocio. |
| `controller/ProductController.java` | Controller | Los endpoints HTTP. **El tema central de hoy.** |

## Cómo correr el proyecto

En NetBeans: clic derecho en el proyecto → **Run** (o el botón del triángulo
verde). La aplicación queda funcionando en `http://localhost:8080`.

Un detalle: el proyecto **arranca aunque no hayas completado los TODO todavía**.
Si llamás a un endpoint que aún no completaste, va a fallar a propósito. Eso está
bien: lo vas a ver fallar, lo completás, y lo ves funcionar. Ese es el juego.

### El servidor se recarga solo al guardar

No hace falta parar y volver a correr cada vez que cambiás algo. Este proyecto usa
**Spring Boot DevTools**: cuando guardás (Ctrl+S), el servidor se reinicia solo.

Para que funcione en NetBeans hay que activar una opción **una sola vez**:
clic derecho en el proyecto → **Properties → Build → Compile** → habilitar
**"Compile on Save"**. Esto hace que al guardar, NetBeans recompile, y ahí
DevTools detecta el cambio y reinicia. En la consola vas a ver un reinicio corto.

## Tu plan de trabajo (seguilo en este orden)

Vamos a completar las capas **de adentro hacia afuera**: primero el Repository,
después el Service y al final el Controller. Así, cuando llegues a los endpoints
(lo más importante), las capas de abajo ya van a estar respondiendo.

### Paso 1 — Repository (TODO 1 a 4)

Archivo: `repository/ProductRepository.java`. Mirá cómo está hecho `findAll()` y
seguí ese estilo. Tu tarea:

- **TODO 1** — `findById`: devolver un producto por su id (puede no existir).
- **TODO 2** — `save`: guardar un producto (y darle un id si no tiene).
- **TODO 3** — `deleteById`: eliminar un producto por id.
- **TODO 4** — `existsById`: decir si existe un producto con ese id.

### Paso 2 — Service (TODO 5 a 8)

Archivo: `service/ProductService.java`. Fijate cómo `findAll()` simplemente le
**pide los datos al Repository**. Acá vas a ver que el Service casi siempre
delega. Tu tarea:

- **TODO 5** — `findById`
- **TODO 6** — `create`
- **TODO 7** — `delete`
- **TODO 8** — `exists`

### Paso 3 — Controller (TODO 9 a 12) ⭐ lo más importante

Archivo: `controller/ProductController.java`. Acá es donde devolvemos JSON y
elegimos el código de estado con `ResponseEntity`. El endpoint `findAll()` ya
está resuelto como ejemplo. Tu tarea:

- **TODO 9** — `GET /api/products/{id}`: devolver el producto si existe (**200**),
  o **404** si no existe.
- **TODO 10** — `POST /api/products`: crear un producto y responder **201 Created**.
- **TODO 11** — `PUT /api/products/{id}`: actualizar un producto existente (**200**),
  o **404** si no existe.
- **TODO 12** — `DELETE /api/products/{id}`: eliminar un producto (**204 No
  Content**), o **404** si no existe.

## Cómo probar que tus endpoints funcionan

Abrí el archivo `requests.http`. Si usás VS Code, instalá la extensión
**REST Client** (`humao.rest-client`) y vas a ver un botón **"Send Request"**
arriba de cada petición. En IntelliJ funciona sin instalar nada.

La idea es probar **cada endpoint apenas lo terminás**:

1. Apenas arrancás la app, `GET /api/products` ya funciona → fijate que responde **200**.
2. Cuando termines el TODO 9: probá `GET /api/products/1` (debería dar **200**) y
   `GET /api/products/999` (debería dar **404**).
3. Cuando termines el TODO 10: probá el `POST` → debería dar **201**.
4. Y así con cada uno.

Cada vez, mirá DOS cosas: el **código de estado** y el **JSON** que devuelve.
Ese es el hábito que queremos que te lleves: **implementás, probás, y confirmás
que la respuesta es la correcta.**

## Problemas comunes

### "Port 8080 was already in use"

Significa que quedó **un servidor viejo corriendo** y el nuevo no puede usar el
puerto. Pasa cuando cerrás la pestaña de salida sin frenar el servidor, o cuando
le das Run de nuevo sin parar el anterior. Soluciones, de la más simple a la más
drástica:

1. **Botón Stop (rojo):** si todavía ves la pestaña de salida del proyecto en
   NetBeans, apretá el cuadradito rojo (Stop) que está a la izquierda.
2. **Administrador de tareas:** apretá `Ctrl + Shift + Esc`, buscá un proceso
   llamado **"OpenJDK Platform binary"** (NO toques el que dice "Apache NetBeans
   IDE", ese es el programa), seleccionalo y **Finalizar tarea**. Volvé a correr.
3. **Cambiar el puerto:** en `application.properties` poné `server.port=8081`,
   guardá y corré. Acordate de usar `:8081` en el navegador y en el `.http`.
4. **Reiniciar la computadora:** si nada de lo anterior funciona, esto siempre
   libera el puerto.

> **Para que no vuelva a pasar:** frená SIEMPRE el servidor con el botón rojo
> (Stop) antes de cerrar la pestaña o volver a correr. Ese hábito evita el 90%
> de estos errores.

## ¿Y el DTO, el Mapper, la base de datos?

Buena pregunta si ya escuchaste esos nombres. Hoy devolvemos el modelo directo
para mantenerlo simple. En las próximas clases vamos a ver por qué en una
aplicación real conviene no hacerlo, y vamos a conectar una base de datos de
verdad. Un paso a la vez. Primero, dominá esto.
