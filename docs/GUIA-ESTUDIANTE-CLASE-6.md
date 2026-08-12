# Guía de estudiante — Clase 6

La guía completa y paso a paso está en el `README.md` raíz. Se dejó allí de
forma intencional para que la primera pantalla del repositorio contenga:

- el punto de partida exacto desde `clase-5`;
- etapas paso a paso con código esperado y puntos de control;
- el modelado de la relación 1 a N entre `Categoria` y `Vacante`;
- el uso de query methods en Spring Data JPA (`findByCategoriaId`, `findByEmpresaContainingIgnoreCase`, `existsByCategoriaId`);
- las reglas de negocio transaccionales en el Service (bloquear eliminación con vacantes con estado `409 Conflict`);
- la prevención de ciclos de recursión en la respuesta JSON usando DTOs planos;
- pruebas con Thunder Client / `requests.http` y consola H2;
- el prompt tutor de IA optimizado para principiantes.

La rama `clase-6` contiene el código de referencia final. La rama `clase-5`
es la plantilla recomendada para que el estudiante comience a realizar los cambios.
