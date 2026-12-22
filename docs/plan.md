# Qué se cuece: plan del proyecto

Última revisión: 2026-12-22. Nombre técnico: `quesecuece`. Icono: una Q en forma de sartén vista desde arriba.

## Objetivo

Aplicación móvil (PWA) para gestionar la alimentación doméstica: despensa, lista de la compra, recetas y planificación semanal de menús.

- **Sin tiendas de aplicaciones:** se instala desde una URL.
- **Aprendizaje:** Spring Modulith en el backend y React en el frontend.
- **Coste cero en el MVP:** solo capas gratuitas.

## Decisiones

| Pieza | Decisión | Estado |
|---|---|---|
| Backend | Java, Spring Boot y Spring Modulith | Decidido |
| Alojamiento del backend | Google Cloud Run, facturación por petición | Decidido |
| Base de datos principal | Neon (PostgreSQL) | Decidido |
| Base de datos de `recipes` | MongoDB Atlas, a partir de la fase 4 | Decidido |
| Frontend | React, TypeScript, Vite, `vite-plugin-pwa` y Tailwind CSS | Según el plan inicial |
| Alojamiento del frontend | Cloudflare Pages | Propuesto |
| Repositorio | GitHub, público y único para backend y frontend | Decidido |
| Estructura del código | Primero el dominio: módulos en el backend y Scope Rule en el frontend | Decidido |
| Idioma | Código en inglés; `docs/` y textos de la app en español | Decidido |
| Integración continua | GitHub Actions desde el primer esqueleto | Decidido |
| Despliegue continuo | Al fusionar en `main`, a partir de la fase 3 | Decidido |
| Lectura de tickets | Tesseract.js en el navegador | Propuesto |

## Módulos

| Módulo | Responsabilidad | Persistencia |
|---|---|---|
| `pantry` | Existencias y fechas de caducidad | PostgreSQL |
| `shopping` | Lista de la compra; publica `ProductPurchasedEvent` | PostgreSQL |
| `planner` | Calendario semanal; cruza recetas, despensa y compra | PostgreSQL |
| `recipes` | Platos, ingredientes y pasos | MongoDB |

- Solo la raíz de cada paquete es pública; los subpaquetes son internos.
- La comunicación entre módulos prioriza los eventos de dominio.
- Un test con `ApplicationModules.verify()` valida las fronteras.
- `planner` guarda el `recipeId` y consulta la API pública de `recipes`: no hay joins ni transacción común entre las dos bases de datos.
- Propuesta: mantener el registro de eventos en PostgreSQL y evitar que `recipes` publique eventos críticos.

## Límites gratuitos

Consultados en las páginas oficiales el 2026-12-22. Conviene revisarlos antes de desplegar.

| Servicio | Límite | Fuente |
|---|---|---|
| Cloud Run | 180.000 vCPU-s, 360.000 GiB-s y 2 M de peticiones al mes | <https://cloud.google.com/run/pricing> |
| Artifact Registry | 0,5 GiB de imágenes | <https://cloud.google.com/artifact-registry/pricing> |
| Neon | 1 GB y 100 CU-h al mes por proyecto | <https://neon.com/pricing> |
| MongoDB Atlas | 512 MB y 100 operaciones/s; pausa tras 30 días sin conexiones | <https://www.mongodb.com/docs/atlas/reference/free-shared-limitations/> |
| Cloudflare Pages | 500 builds al mes | <https://developers.cloudflare.com/pages/platform/limits/> |

## Riesgos técnicos

- **Cobros en Cloud Run:** requiere tarjeta y el tráfico de salida gratuito solo cubre Norteamérica. Configurar una alerta de presupuesto, un máximo de 1 instancia y la limpieza de imágenes antiguas.
- **Eventos asíncronos:** Cloud Run restringe la CPU al enviar la respuesta, por lo que un `@ApplicationModuleListener` puede quedar a medias. Usar un registro de eventos persistente y reenviar los pendientes.
- **Memoria de la JVM:** partir de 1 GiB y `-XX:MaxRAMPercentage=50`, y ajustar con mediciones.
- **Consumo de Neon:** configurar `minimumIdle=0` en Hikari para que la base de datos pueda suspenderse.
- **Arranque en frío:** mostrar un estado de carga en la primera petición y activar el startup CPU boost.
- **Gemini:** sus condiciones exigen el servicio de pago si la app se ofrece a usuarios del EEE.

## Hoja de ruta

1. **Backend base:** proyecto Spring Boot y Modulith, PostgreSQL, y módulos `pantry` y `shopping` conectados por eventos.
2. **Frontend base:** PWA con las vistas de despensa y compra.
3. **Despliegue temprano:** probar la aplicación real en el teléfono.
4. **Ampliación:** `recipes` con MongoDB Atlas, `planner` y lectura de tickets.

## Alternativas descartadas

- **Koyeb:** sus planes empiezan en 29 $ al mes.
- **AWS Amplify:** el código de servidor corre en Node.js. Aprender AWS no es un objetivo.
- **Supabase:** 500 MB y pausa tras una semana de inactividad.
- **Railway y Render:** 512 MB de RAM. Railway queda como alternativa sin tarjeta.
- **Oracle Cloud:** exige administrar el servidor y puede reclamarlo por inactividad.
