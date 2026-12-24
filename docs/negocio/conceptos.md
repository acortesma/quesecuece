# Conceptos

Los términos del producto y su significado. Se usan igual en la app, en la documentación y al hablar de ella.

Un término puede aparecer aquí antes de estar construido; lo que ya funciona se describe en la página de cada actividad.

| Concepto | Qué es | Ejemplo | Módulo |
|---|---|---|---|
| **Familia** | Grupo de personas que comparten sus productos propios, sus preparados y una o varias casas | Las dos personas de casa | `household` |
| **Casa** | Lugar con su propia despensa y su propia lista. De momento, una por familia | Casa principal | `household` |
| **Producto** | Algo que se compra, sea comida o no. Existe una sola vez, y la despensa, la lista y las recetas apuntan a él | Huevos | `catalog` |
| **Catálogo** | Productos básicos, iguales para todas las familias | Pepinos | `catalog` |
| **Producto propio** | Producto que no está en el catálogo y solo existe para una familia | Tarta de Marta | `catalog` |
| **Preparado** | Algo hecho en casa, que no se compra | Carillas | Por decidir |
| **Despensa** | Los productos que se usan en casa, cada uno con su estado aproximado o, si interesa, sus unidades. Al gastarse no se borran: pasan a *no hay* | Huevos: queda poco | `pantry` |
| **Estado** | Cuánto queda de un producto, de forma aproximada: *hay*, *queda poco* o *no hay* | Arroz: hay | `pantry` |
| **Congelador** | Preparados y productos guardados por paquetes o raciones, con su fecha | Lentejas: 3 raciones, 10 de diciembre | `pantry` |
| **Lista de la compra** | Lo que hace falta comprar, separado por tienda | Huevos, en Mercadona | `shopping` |
| **Cualquier tienda** | Sección de la lista para lo que no tiene tienda o da igual dónde comprarlo | Papel de cocina | `shopping` |
| **Compra puntual** | Producto que desaparece al gastarse, salvo que se guarde en la despensa | Tarta de cumpleaños | `shopping`, `pantry` |
| **Terminar compra** | Acción que pasa a la despensa todo lo marcado y lo retira de la lista | Los huevos marcados pasan a *hay* | `shopping`, `pantry` |
| **Comidas** | Recetario corto de la casa | Lentejas | `recipes` |
| **Plan semanal** | Qué se come cada día | Martes: lentejas del congelador | `planner` |
