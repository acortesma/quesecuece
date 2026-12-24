# Conceptos

Los términos del producto y su significado. Se usan igual en la app, en la documentación y al hablar de ella.

Un término puede aparecer aquí antes de estar construido; lo que ya funciona se describe en la página de cada actividad.

| Concepto | Qué es | Ejemplo | Módulo |
|---|---|---|---|
| **Familia** | Grupo de personas que comparten sus productos propios y una o varias casas | Las dos personas de casa | `household` |
| **Casa** | Lugar con su propia despensa y su propia lista. De momento, una por familia | Casa principal | `household` |
| **Producto** | Algo que se compra, sea comida o no. Existe una sola vez, y la despensa, la lista y las recetas apuntan a él | Huevos | `catalog` |
| **Catálogo** | Productos básicos, iguales para todas las familias | Pepinos | `catalog` |
| **Producto propio** | Producto que no está en el catálogo y solo existe para una familia | Kéfir de cabra | `catalog` |
| **Preparado** | Raciones que quedan de algo cocinado en casa. No se compra | Carillas: 3 raciones | `pantry` |
| **Despensa** | Lista única de lo que hay en casa: los productos que se suelen usar, con su estado aproximado o, si interesa, sus unidades, y los preparados. Al gastarse, un producto no se borra: pasa a *no hay* | Huevos: queda poco | `pantry` |
| **Estado** | Cuánto queda de un producto, de forma aproximada: *hay*, *queda poco* o *no hay* | Arroz: hay | `pantry` |
| **Congelado** | Fecha en que se congeló un producto o un preparado. No es un sitio aparte de la despensa | Cinta de lomo: hay, congelado el 24 de diciembre | `pantry` |
| **Lista de la compra** | Lo que hace falta comprar, separado por tienda | Huevos, en Mercadona | `shopping` |
| **Cualquier tienda** | Sección de la lista para lo que no tiene tienda o da igual dónde comprarlo | Papel de cocina | `shopping` |
| **Terminar compra** | Acción que pasa a la despensa todo lo marcado y lo retira de la lista | Los huevos marcados pasan a *hay* | `shopping`, `pantry` |
| **Comidas** | Recetario corto de la casa | Lentejas | `recipes` |
| **Plan semanal** | Qué se come cada día | Martes: lentejas del congelador | `planner` |
