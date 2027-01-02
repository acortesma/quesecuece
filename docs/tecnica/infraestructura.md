# Infraestructura

Dónde se despliega la app, qué límites tiene y qué vigilar. **Coste cero en el MVP:** solo capas gratuitas. Última revisión: 2027-01-02.

## Decisiones

| Pieza | Decisión | Estado |
|---|---|---|
| Alojamiento del backend | Google Cloud Run, facturación por petición | Decidido |
| Empaquetado del backend | Imagen de contenedor *distroless* con caché AOT de Java | Decidido |
| Base de datos principal | Neon (PostgreSQL) | Decidido |
| Base de datos de `recipes` | MongoDB Atlas, a partir de la etapa 3 | Decidido |
| Alojamiento del frontend | Cloudflare Workers, con archivos estáticos | Decidido |
| Despliegue continuo | Al fusionar en `main`, desde la etapa 1 | Decidido |

## Límites gratuitos

Consultados en las páginas oficiales el 2026-12-22; el de Cloudflare, el 2026-12-31. Conviene revisarlos antes de desplegar.

| Servicio | Límite | Fuente |
|---|---|---|
| Cloud Run | 180.000 vCPU-s, 360.000 GiB-s y 2 M de peticiones al mes | <https://cloud.google.com/run/pricing> |
| Artifact Registry | 0,5 GiB de imágenes | <https://cloud.google.com/artifact-registry/pricing> |
| Neon | 1 GB y 100 CU-h al mes por proyecto | <https://neon.com/pricing> |
| MongoDB Atlas | 512 MB y 100 operaciones/s; pausa tras 30 días sin conexiones | <https://www.mongodb.com/docs/atlas/reference/free-shared-limitations/> |
| Cloudflare Workers | Archivos estáticos sin límite de peticiones. Con código propio, 100.000 peticiones al día y 10 ms de CPU por petición; al superar las diarias, devuelve un error | [Archivos estáticos](https://developers.cloudflare.com/workers/static-assets/billing-and-limitations/) y [límites](https://developers.cloudflare.com/workers/platform/limits/) |

## Riesgos

- **Cobros en Cloud Run:** requiere tarjeta y el tráfico de salida gratuito solo cubre Norteamérica. Configurar una alerta de presupuesto, un máximo de 1 instancia y la limpieza de imágenes antiguas.
- **Memoria de la JVM:** partir de 1 GiB y `-XX:MaxRAMPercentage=50`, y ajustar con mediciones.
- **Consumo de Neon:** configurar `minimumIdle=0` en Hikari para que la base de datos pueda suspenderse.
- **Arranque en frío:** usar la [caché AOT](#imagen-del-backend), mostrar un estado de carga en la primera petición y activar el startup CPU boost.

## Imagen del backend

Cloud Run despliega una imagen de contenedor, que se construye con [`backend/Dockerfile`](../../backend/Dockerfile). El frontend no la necesita: son archivos estáticos.

**La imagen base** es *distroless* de Google, `gcr.io/distroless/java25-debian13:nonroot`: lleva Java Temurin 25 y un usuario sin privilegios, pero no shell ni gestor de paquetes.

- Para entrar con una terminal en local existe la etiqueta `debug-nonroot`: `docker build --build-arg BASE=gcr.io/distroless/java25-debian13:debug-nonroot .`
- Tendrá soporte hasta tres meses después de que salga Debian 14; entonces hay que cambiar la etiqueta.

**La caché AOT** guarda en la imagen las clases ya cargadas y enlazadas, para que Java no repita ese trabajo en cada arranque. Se genera en una etapa previa de la construcción, arrancando la aplicación una vez sin base de datos.

| Tiempo de arranque | 1 CPU | 2 CPU |
|---|---|---|
| Sin caché | 18-22 s | 7,4 s |
| Con caché | 6,6-8,3 s | 4,2 s |

Medido en local el 2026-12-24 con la base Temurin sobre Ubuntu; con *distroless* el arranque es similar. Son datos con 1 GiB de memoria, el esqueleto del backend y dos arranques por caso. Falta medirlo en Cloud Run.

- **Comprobación en la CI:** construye la imagen, la arranca con PostgreSQL y falla si no puede usar la caché. En producción arrancaría igual, pero más lenta y sin avisar.
- **Tamaño:** la caché añade unos 20 MiB, hasta unos 140 MiB comprimidos. Las versiones comparten las capas que no cambian.
- **Pendiente:** probar con Bruno esa misma imagen, con el primer endpoint; publicarla y desplegarla, cuando existan las cuentas.

## Despliegue del frontend

Lo hace el trabajo `deploy-frontend` de [`ci.yml`](../../.github/workflows/ci.yml) al fusionar en `main`, solo si los demás trabajos terminan en verde. Publica `dist/` en el Worker `quesecuece` con Wrangler.

- **Configuración:** está en [`wrangler.jsonc`](../../frontend/wrangler.jsonc), no en el panel de Cloudflare. Cada PR que cambia el frontend la comprueba sin publicar.
- **Rutas internas:** una dirección que no es un archivo devuelve `index.html`, para que la app la resuelva.
- **Cabeceras de seguridad:** están en [`_headers`](../../frontend/public/_headers). El navegador solo carga recursos del propio dominio y ninguna otra web puede mostrar la app dentro de un marco. Si la app va a llamar a otro dominio, como el del backend o Sentry, hay que permitirlo ahí; si no, el navegador lo bloquea.
- **Credenciales:** `CLOUDFLARE_API_TOKEN` y `CLOUDFLARE_ACCOUNT_ID` son secretos del entorno `production` de GitHub, al que solo accede `main`. El token solo puede editar Workers.
- **Versión nueva en el móvil:** se descarga al abrir la app y se usa a partir de la siguiente apertura.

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

- **Imagen base Temurin:** sobre Ubuntu ocupa 181 MiB comprimida con nuestra aplicación y sobre UBI, 198, frente a los 139 de *distroless*. Alpine ocupa 144, pero usa otra librería base de C sin aportar nada a cambio.
- **Crear la imagen con `spring-boot:build-image`:** evita el `Dockerfile`, pero oculta qué lleva la imagen y da menos control sobre su tamaño.
- **Generar la caché AOT con base de datos:** ahorra menos de un segundo más y complica la construcción.
- **Cloudflare Pages:** sigue funcionando, pero [Cloudflare recomienda Workers](https://developers.cloudflare.com/workers/best-practices/workers-best-practices/) para proyectos nuevos. Además, un Worker puede [reenviar `/api` a Cloud Run](arquitectura.md#acceso-y-sesión) para que el navegador vea un único dominio.
- **Koyeb:** sus planes empiezan en 29 $ al mes.
- **AWS Amplify:** el código de servidor corre en Node.js. Aprender AWS no es un objetivo.
- **Supabase:** 500 MB y pausa tras una semana de inactividad.
- **Railway y Render:** 512 MB de RAM. Railway queda como alternativa sin tarjeta.
- **Oracle Cloud:** exige administrar el servidor y puede reclamarlo por inactividad.
- **Grafana Cloud:** capa gratuita amplia, pero otra cuenta para ver casi lo mismo que ofrece Google Cloud.
