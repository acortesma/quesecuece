# Infraestructura

Dónde se despliega la app, qué límites tiene y qué vigilar. **Coste cero en el MVP:** solo capas gratuitas. Última revisión: 2026-12-24.

## Decisiones

| Pieza | Decisión | Estado |
|---|---|---|
| Alojamiento del backend | Google Cloud Run, facturación por petición | Decidido |
| Base de datos principal | Neon (PostgreSQL) | Decidido |
| Base de datos de `recipes` | MongoDB Atlas, a partir de la etapa 3 | Decidido |
| Alojamiento del frontend | Cloudflare Pages | Propuesto |
| Despliegue continuo | Al fusionar en `main`, desde la etapa 1 | Decidido |

## Límites gratuitos

Consultados en las páginas oficiales el 2026-12-22. Conviene revisarlos antes de desplegar.

| Servicio | Límite | Fuente |
|---|---|---|
| Cloud Run | 180.000 vCPU-s, 360.000 GiB-s y 2 M de peticiones al mes | <https://cloud.google.com/run/pricing> |
| Artifact Registry | 0,5 GiB de imágenes | <https://cloud.google.com/artifact-registry/pricing> |
| Neon | 1 GB y 100 CU-h al mes por proyecto | <https://neon.com/pricing> |
| MongoDB Atlas | 512 MB y 100 operaciones/s; pausa tras 30 días sin conexiones | <https://www.mongodb.com/docs/atlas/reference/free-shared-limitations/> |
| Cloudflare Pages | 500 builds al mes | <https://developers.cloudflare.com/pages/platform/limits/> |

## Riesgos

- **Cobros en Cloud Run:** requiere tarjeta y el tráfico de salida gratuito solo cubre Norteamérica. Configurar una alerta de presupuesto, un máximo de 1 instancia y la limpieza de imágenes antiguas.
- **Memoria de la JVM:** partir de 1 GiB y `-XX:MaxRAMPercentage=50`, y ajustar con mediciones.
- **Consumo de Neon:** configurar `minimumIdle=0` en Hikari para que la base de datos pueda suspenderse.
- **Arranque en frío:** mostrar un estado de carga en la primera petición y activar el startup CPU boost.

## Monitorización

Decidida y pendiente de montar con el primer despliegue. El objetivo es enterarse de los errores y de cualquier riesgo de cobro, sin paneles.

| Qué vigilar | Herramienta | Capa gratuita |
|---|---|---|
| Errores y logs del backend | Google Cloud Logging y Error Reporting, incluidos con Cloud Run | 50 GiB de logs al mes, guardados 30 días; Error Reporting no se cobra |
| Errores del frontend en los iPhone | Sentry | 5.000 errores al mes, 30 días, 1 usuario y avisos por correo |
| Gasto | Alerta de presupuesto de Google Cloud | Incluida |
| Que un despliegue funciona | [Bruno en `prod`](desarrollo.md#cuándo-se-ejecuta-bruno) | Sin coste |

Límites consultados el 2026-12-24 en los precios de [Google Cloud](https://cloud.google.com/stackdriver/pricing) y [Sentry](https://sentry.io/pricing/).

- **Sin vigilantes periódicos que consulten la base de datos**, como UptimeRobot sobre `/actuator/health`. Neon se suspende tras 5 minutos sin uso; una llamada cada 5 minutos la mantendría despierta unas 180 CU-h al mes, según una estimación con el tamaño mínimo, y el plan gratuito da 100.
- **Privacidad:** a Sentry no se envían correos, nombres ni el contenido de la lista.
- **Por confirmar al desplegar:** cómo avisa Google Cloud por correo de un error nuevo.

## Alternativas descartadas

- **Koyeb:** sus planes empiezan en 29 $ al mes.
- **AWS Amplify:** el código de servidor corre en Node.js. Aprender AWS no es un objetivo.
- **Supabase:** 500 MB y pausa tras una semana de inactividad.
- **Railway y Render:** 512 MB de RAM. Railway queda como alternativa sin tarjeta.
- **Oracle Cloud:** exige administrar el servidor y puede reclamarlo por inactividad.
- **Grafana Cloud:** capa gratuita amplia, pero otra cuenta para ver casi lo mismo que ofrece Google Cloud.
