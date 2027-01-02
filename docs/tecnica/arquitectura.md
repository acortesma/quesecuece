# Arquitectura

Con qué se construye la app y cómo se organiza el código. Dónde se despliega y qué límites tiene: [infraestructura](infraestructura.md). Última revisión: 2027-01-02.

## Objetivos técnicos

- **Sin tiendas de aplicaciones:** PWA que se instala desde una URL.
- **Aprendizaje:** Spring Modulith en el backend y React en el frontend.

Nombre técnico: `quesecuece`. Icono: una Q en forma de sartén vista desde arriba.

## Decisiones

| Pieza | Decisión | Estado |
|---|---|---|
| Backend | Java, Spring Boot y Spring Modulith | Decidido |
| Frontend | React, TypeScript, Vite, `vite-plugin-pwa` y Tailwind CSS | Según el plan inicial |
| Repositorio | GitHub, público y único para backend y frontend | Decidido |
| Estructura del código | Primero el dominio: módulos en el backend y Scope Rule en el frontend | Decidido |
| Idioma | Código, commits y títulos de issues y PR en inglés; `docs/`, cuerpo de issues y PR y textos de la app en español | Decidido |
| Acceso | Cuenta de Google, limitada a los correos autorizados, con [sesión en el servidor](#acceso-y-sesión) | Decidido |
| Integración continua | GitHub Actions desde el primer esqueleto | Decidido |
| Formato del código | Automático y comprobado en la CI: Palantir Java Format con Spotless en el backend y Oxfmt en el frontend. En Java, una línea en blanco separa la firma de cada método de su cuerpo | Decidido |
| Estructura del código | `ArchitectureTest` comprueba con ArchUnit las capas de cada módulo, los nombres por carpeta y la forma de casos de uso, endpoints y entidades | Decidido |
| Nulos en Java | NullAway impide compilar si un valor puede ser nulo y no se declara con `@Nullable`. Se revisa tras el primer módulo, por si obliga a más parches que errores evita | Decidido |
| Errores | Cada módulo tiene un catálogo de códigos. Una única excepción y un único gestor, en `shared`, los convierten en `ProblemDetail` con su código, para que el frontend los distinga | Con el primer módulo |
| Migraciones | Flyway, con fecha y hora como versión para que dos ramas no elijan la misma. Se aplican aunque lleguen desordenadas | Con el primer módulo |
| Código repetitivo en Java | `record` para los datos inmutables; Lombok para entidades, inyección de dependencias y logs. Los objetos se crean con el constructor, para que un campo olvidado no compile; `@Builder`, solo con varios campos opcionales o fáciles de cruzar | Con el primer módulo |
| Documentación de la API | springdoc la genera desde el código, con las anotaciones en una interfaz aparte del controlador, y Swagger UI solo se activa en local. No es el contrato con el frontend, que [se define con Zod](desarrollo.md#contrato-entre-frontend-y-backend) | Con el primer endpoint |
| Seguridad del código | CodeQL analiza el código y Dependabot propone actualizar las dependencias | Decidido |
| Instalación de paquetes npm | Seguimos con npm, con las protecciones que pnpm trae por defecto activadas en [`.npmrc`](../../frontend/.npmrc): las dependencias no ejecutan scripts al instalarse, no se instalan versiones con menos de 7 días ni paquetes desde Git | Decidido |
| SonarQube Cloud | Se valora tras la primera funcionalidad, para duplicación, complejidad y cobertura | Aplazado |

## Módulos

| Módulo | Responsabilidad | Persistencia |
|---|---|---|
| `household` | Familias, casas y miembros | PostgreSQL |
| `catalog` | Productos básicos globales y productos propios de cada familia; evita nombres duplicados | PostgreSQL |
| `pantry` | Estado o unidades de cada producto, preparados por raciones y fecha de congelado | PostgreSQL |
| `shopping` | Lista de la compra, tiendas y tienda habitual de cada producto; publica `ProductPurchasedEvent` | PostgreSQL |
| `planner` | Calendario semanal; cruza recetas, despensa y compra | PostgreSQL |
| `recipes` | Platos, ingredientes y pasos | MongoDB |

- A quién pertenece cada dato: el catálogo básico es global; los productos propios, de la familia; la despensa, con sus preparados, las tiendas y la lista, de cada casa. Hasta la etapa 5 cada familia tiene una sola casa.
- `pantry`, `shopping` y `recipes` guardan el identificador del producto, nunca su nombre.
- Solo la raíz de cada paquete es pública; los subpaquetes son internos. La excepción es `shared`, que reúne lo que usan varios módulos y abre las carpetas necesarias.
- La comunicación entre módulos prioriza los eventos de dominio, salvo para consultar el [catálogo](#catálogo).
- El teléfono envía el estado final de un producto, nunca «pasa al siguiente», y añadir uno que ya está devuelve el existente. Así una petición repetida o tardía no cambia el resultado.
- `ModularityTest` valida las fronteras entre módulos con `ApplicationModules.verify()`.
- `planner` guarda el `recipeId` y consulta la API pública de `recipes`: no hay joins ni transacción común entre las dos bases de datos.
- Propuesta: mantener el registro de eventos en PostgreSQL y evitar que `recipes` publique eventos críticos.

### Catálogo

- **Consulta:** los demás módulos llaman a `CatalogAPI`, que tiene un método para un producto y otro para varios de una vez, y así no hay una consulta por cada elemento de una lista. Es una lectura en el mismo proceso, y copiar los nombres con eventos obligaría a sincronizarlos. `catalog` no depende de `pantry`, `shopping` ni `recipes`.
- **Productos básicos:** se cargan con una migración de Flyway, con identificadores autogenerados, y se cambian por PR. Comparten tabla con los productos propios, así que un identificador fijo podría chocar con uno generado.
- **Duplicados:** una restricción única impide dos nombres iguales tras normalizarlos. La pregunta por nombres parecidos la hace el frontend.
- **Creación:** crear un producto que ya existe devuelve el existente, sin error. Puede ocurrir al sincronizar lo añadido sin cobertura.
- **Búsqueda:** el teléfono guarda el catálogo completo y busca en local.

## Acceso y sesión

```text
iPhone ──► Cloudflare (un único dominio)
              ├── pantallas
              └── /api ──► backend ──► PostgreSQL (sesiones)
                             └──► Google (solo al entrar)
```

- **Un único dominio:** el Worker sirve el frontend y reenvía `/api` al backend. Con dominios distintos, Safari bloquearía las cookies.
- **Sesión:** el backend gestiona la entrada con Google y entrega una cookie que JavaScript no puede leer. La sesión se guarda en PostgreSQL, porque Cloud Run se apaga cuando no se usa.
- **CSRF:** la cookie obliga a proteger las peticiones que modifican datos, con el mecanismo de Spring Security.
- **Auditoría:** quién crea o cambia un dato se obtiene del `SecurityContext` y se guarda el identificador interno de la cuenta, nunca el correo. Un evento entre módulos se procesa en otro hilo, sin usuario actual, así que debe llevar quién lo provocó.
- **Descartado, un token guardado en el teléfono:** queda al alcance de un script malicioso y complica renovarlo y cerrar la sesión.
- **Por comprobar:** que la entrada con Google vuelva a la app instalada en el iPhone, el consumo en las capas gratuitas y cómo impedir que se llame a Cloud Run sin pasar por Cloudflare.

## Riesgos técnicos

- **Eventos asíncronos:** Cloud Run restringe la CPU al enviar la respuesta, por lo que un `@ApplicationModuleListener` puede quedar a medias. Usar un registro de eventos persistente y reenviar los pendientes.
- **Gemini:** sus condiciones exigen el servicio de pago si la app se ofrece a usuarios del EEE.

## Alcance técnico por etapa

Las etapas son las de la [visión](../vision.md#etapas). Cada una incluye backend, frontend y despliegue, y termina con algo que se usa en casa.

| Etapa | Alcance técnico |
|---|---|
| 1. Lista compartida | Esqueletos con CI, primer despliegue, casa con dos miembros, catálogo de productos, despensa con tres estados y lista por tienda |
| 2. Despensa y congelador | Unidades opcionales, preparados por raciones, fecha de congelado y avisos |
| 3. Comidas | `recipes` con MongoDB Atlas y cruce con la despensa |
| 4. Plan semanal | `planner` y generación de la lista de la compra |
| 5. Extras | IA, orden por pasillos y varias casas |

La etapa 1 se divide en entregas pequeñas: la primera despliega una pantalla mínima en el teléfono para validar el recorrido completo.

## Por decidir

- Dependencias entre módulos, salvo la consulta al catálogo. La primera: cómo sabe `pantry` de qué casa es quien hace la petición.
- Cómo se autentican los tests de Bruno en local, CI y producción, sin pasar por la pantalla de Google ni abrir un acceso alternativo en producción.
- Solución técnica para marcar sin cobertura y enviar los cambios después.
