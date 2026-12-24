# Documentación

Punto de entrada: qué página responde a cada pregunta.

| Pregunta | Página |
|---|---|
| ¿Qué queremos construir y por qué? | [Visión](vision.md) |
| ¿Qué significa un término? | [Conceptos](negocio/conceptos.md) |
| ¿Cómo se comporta la app hoy? | `negocio/`, una página por actividad. Aún no hay ninguna: llegan con la primera funcionalidad |
| ¿Qué hemos acordado y falta por construir? | [Etapa 1: lista compartida](etapas/1-lista-compartida.md) y [etapa 2: despensa y congelador](etapas/2-despensa-y-congelador.md) |
| ¿Con qué se construye y qué módulos hay? | [Arquitectura](tecnica/arquitectura.md) |
| ¿Cómo se desarrolla y se prueba? | [Desarrollo](tecnica/desarrollo.md) |
| ¿Dónde se despliega y qué límites tiene? | [Infraestructura](tecnica/infraestructura.md) |
| ¿Qué tareas hay pendientes? | [Issues](https://github.com/acortesma/quesecuece/issues) |

## Dónde va cada cosa

| Carpeta | Contiene | Cuándo cambia |
|---|---|---|
| `negocio/` | Reglas y flujos **vigentes**, y los conceptos, que pueden adelantarse al código | En la PR que cambia el comportamiento |
| `etapas/` | Lo acordado y aún sin construir | Al acordar algo y al implementarlo |
| `tecnica/` | Arquitectura, desarrollo e infraestructura | En la PR que cambia la decisión |

1. **Cada regla vive en un solo sitio:** la página de la actividad en la que la persona la nota. Las demás la enlazan; la visión y los conceptos solo la resumen. «Terminar compra» va en `comprar.md` aunque cambie la despensa.
2. **Cada página de actividad nombra los módulos que intervienen.** Una funcionalidad que cruza varios módulos sigue teniendo una sola página.
3. **Una regla pasa de `etapas/` a `negocio/` en la PR que la implementa.** Cuando un documento de etapa se queda sin nada pendiente, se borra; Git conserva el historial.
