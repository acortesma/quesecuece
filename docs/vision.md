# Visión del producto

**Qué se cuece** centraliza la cocina de una casa: qué hay, qué comprar, qué comer y qué preparar. Quita trabajo mental sin pedir mantenimiento a cambio.

Este documento marca un rumbo, no requisitos cerrados. El detalle de cada etapa vive en `docs/etapas/`, empezando por la [etapa 1](etapas/1-lista-compartida.md). Última revisión: 2026-12-23.

## Problemas que resuelve

- La comida se decide media hora antes y se acaba haciendo lo primero que surge.
- Hay platos que gustan y se olvidan.
- Los preparados se acumulan en el congelador porque nadie recuerda que están.
- Dos personas se coordinan con notas, WhatsApp y llamadas.

## Para quién es

De momento, solo para una casa con dos personas. No se diseña para el público, pero tampoco se toman decisiones que impidan abrirla más adelante.

## Principios

1. **Sin mantenimiento:** los datos se actualizan como efecto de comprar, cocinar o planificar. Si la app obliga a llevar un inventario, ha fracasado.
2. **Lo nuestro, no un catálogo:** un conjunto corto de productos y comidas propios, sin recetas exóticas ni listas globales.
3. **Compartido:** todos los miembros de la casa ven y cambian lo mismo.
4. **El plan orienta, no obliga:** se puede cambiar o saltar sin penalización.

## El ciclo

Plan semanal → lista de la compra → compra → despensa y congelador → cocinar → siguiente plan.

## Conceptos

| Concepto | Qué es | Ejemplo |
|---|---|---|
| **Casa** | Grupo de personas que comparten todo lo demás | Casa principal |
| **Despensa** | Los productos que se usan en casa, cada uno con su estado aproximado o, si interesa, sus unidades. Al gastarse no se borran: pasan a *no hay* | Huevos: queda poco |
| **Congelador** | Preparados caseros, con raciones exactas y fecha | Lentejas: 3 raciones, 10 de diciembre |
| **Lista de la compra** | Lo que hace falta comprar, separado por tienda | Huevos, en Mercadona |
| **Comidas** | Recetario corto de la casa | Lentejas |
| **Plan semanal** | Qué se come cada día | Martes: lentejas del congelador |

## Funcionalidades

### Casa

- Todos los miembros pueden planificar, comprar y cocinar.
- Más adelante, varias casas: una principal y otras, como la de vacaciones, que importan parte de su configuración.

### Despensa y congelador

- La despensa sustituye a la nota actual: es una única lista con todo lo que se suele usar.
- Los ingredientes tienen tres estados: *hay*, *queda poco* y *no hay*. Un producto solo desaparece si alguien lo quita. Se muestra también la última compra, por ejemplo «6 huevos, hace 5 días».
- Esa cantidad es una referencia de lo comprado, no un inventario exacto.
- Un producto puede pasar a **contarse por unidades** si interesa, por ejemplo «hamburguesas: 4». Es opcional, se activa producto a producto y viene desactivado.
- En un producto contado, comprar suma, cocinar o un toque resta, y al llegar a cero pasa a *no hay*.
- Los preparados del congelador siempre se cuentan, por raciones.
- Una compra puntual, como una tarta de cumpleaños, desaparece al gastarse, salvo que se guarde en la despensa.
- Ingredientes y preparados se consultan juntos.

### Avisos

- Pocos y útiles, a partir de la etapa 2, por ejemplo «saca las lentejas del congelador esta noche».
- Un aviso debe ahorrar un olvido; nunca pide actualizar datos.

### Lista de la compra

- Se prepara repasando la despensa y eligiendo lo que hace falta.
- Se separa por tienda y, más adelante, se ordena según sus pasillos.
- Incluye también lo que no es comida, como papel de cocina o detergente, marcado como no comestible para que no aparezca al buscar qué cocinar.
- Al terminar la compra, lo marcado pasa a la despensa.
- Se pueden añadir productos imprevistos; al buscarlos se ve si ya hay en casa.
- Debe funcionar con mala cobertura, y todos los miembros pueden marcar.

### Comidas

- Añadir una receta debe ser sencillo; la carga inicial podría hacerla un agente de IA.
- Cada comida indica si se puede hacer con lo que hay o qué falta.

### Plan semanal

- Se prepara el fin de semana y genera la lista de la compra.
- Permite cocinar por adelantado y congelar platos o partes.
- Más adelante, una IA propone el plan según las comidas propias, lo comido la semana anterior, lo que lleva tiempo sin comerse y la variedad deseada, como los días de pescado o legumbres.

## Etapas

| Etapa | Resultado para la casa | Señal de éxito |
|---|---|---|
| 1. Lista compartida | Sustituye a la nota y a WhatsApp | Un mes haciendo la compra sin ninguno de los dos |
| 2. Despensa y congelador | Se sabe qué hay sin abrir la puerta | Por definir |
| 3. Comidas | Responde a «¿qué puedo hacer con lo que hay?» | Por definir |
| 4. Plan semanal | La semana y la compra salen de una sola decisión | Por definir |
| 5. Extras | IA, orden por pasillos y varias casas | Por definir |

La lista va primero porque se usa cada semana y llena la despensa sin trabajo extra. Si una etapa no cumple su señal de éxito, se corrige antes de empezar la siguiente.

## Fuera de alcance

- Calorías e información nutricional.
- Precios y gasto.
- Lectura de tickets.
- Fechas de caducidad, salvo la fecha de los preparados del congelador.

## Por concretar en cada etapa

| Etapa | Pregunta |
|---|---|
| 2 | Cómo pasa un producto a *queda poco* o *no hay* con el mínimo esfuerzo |
| 2 | Cómo entran las sobras en el congelador en un par de toques |
| 4 | Si se planifican comidas, cenas o ambas |
| 4 | Qué pasa al comer fuera o con invitados |
| 5 | Qué se comparte entre varias casas y qué es propio de cada una |
