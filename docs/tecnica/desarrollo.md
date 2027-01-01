# Desarrollo

Cómo se construye una funcionalidad, con qué se prueba y en qué entornos. Los comandos están en [`CLAUDE.md`](../../CLAUDE.md#commands). Última revisión: 2026-12-24.

## Recorrido de una funcionalidad

1. **Regla acordada** en el documento de su etapa.
2. **Issue** con la tarea.
3. **Boceto** de la pantalla, si la hay.
4. **PR** con backend, frontend, tests y documentación juntos.
5. **CI** en verde y fusión en `main`.
6. **Despliegue** automático y prueba en el iPhone.

## Qué prueba cada herramienta

De más a menos tests:

| Herramienta | Qué prueba | Estado |
|---|---|---|
| JUnit y Testcontainers | Reglas, casos límite y errores, con PostgreSQL real | En uso |
| Vitest y Testing Library | Componentes del frontend por separado | En uso |
| Bruno | El servicio empaquetado, por HTTP: comportamiento principal de cada endpoint y contrato con el frontend | Con el primer endpoint |
| Playwright | Pocos recorridos completos, como añadir, marcar y terminar la compra | Con la primera pantalla que use la API |
| iPhone | Instalación, uso sin cobertura y volver de otra app | Con el primer despliegue |

- Bruno prueba flujos, como añadir un producto y verlo en la lista, y no endpoints sueltos. Cada flujo crea sus propios datos.
- Un caso límite se prueba en JUnit, no en Bruno: es más rápido y señala mejor el fallo.
- Playwright imita Safari, pero solo permite probar el uso sin conexión en Chromium.

## Contrato entre frontend y backend

Lo define el frontend, que es quien consume las respuestas:

1. El frontend describe con Zod los datos que necesita. De ahí salen sus tipos de TypeScript.
2. Un comando genera desde Zod los JSON Schema, que no se escriben a mano ni se guardan en Git.
3. Bruno valida con ellos las respuestas reales del backend.

| Cambio | Resultado |
|---|---|
| El backend quita o renombra un campo que el frontend usa, o lo devuelve nulo sin estar previsto | Bruno falla |
| El frontend necesita un campo nuevo | Bruno falla hasta que el backend lo devuelve |
| El backend añade un campo que el frontend no usa | Bruno pasa |

El contrato cubre las respuestas. Lo que el frontend envía se comprueba con Playwright.

Los JSON Schema se generan en formato *draft-07*, el que admite Bruno CLI 4.4.0, y permitiendo campos adicionales. Cada uno es un módulo `.js` que exporta el esquema, porque los scripts de Bruno no pueden cargar un archivo `.json`.

## Cuándo se ejecuta Bruno

La colección es la misma; solo cambia el entorno elegido.

| Entorno | Cuándo | Qué se ejecuta |
|---|---|---|
| `local` | Al terminar un desarrollo, con un único comando | Toda la colección |
| `ci` | En cada PR que cambie el backend, el frontend o la colección | Toda la colección |
| `prod` | Tras cada despliegue | Unas pocas peticiones de lectura, sin modificar datos |

En local es un aviso temprano, no un paso obligatorio: lo garantiza la CI.

## Dónde van los tests

| Tests | Directorio | Organización |
|---|---|---|
| JUnit | `backend/src/test/java/` | El mismo paquete que la clase probada |
| Vitest | `frontend/src/` | Junto al archivo probado |
| Bruno | `api-tests/` | Una carpeta por módulo y, dentro, una por flujo; además, `environments/` y `contracts/`, con los JSON Schema generados |
| Playwright | `frontend/e2e/` | Un archivo por recorrido, aunque cruce varios módulos |

Bruno va en la raíz porque comprueba el acuerdo entre las dos partes. Playwright va dentro de `frontend/` porque comparte sus dependencias y su configuración de TypeScript.

## Entornos

- **Local:** el backend arranca con una base de datos desechable.
- **CI:** se crea y se destruye en cada ejecución.
- **Producción:** se actualiza al fusionar en `main`.

No hay un entorno de desarrollo publicado. Una vista previa por PR es posible, pero complica el acceso con Google y los secretos; se valorará si se echa en falta.
