# Etapa 2: despensa y congelador

Saber qué hay en casa sin abrir la puerta, incluido lo que se congela.

Detalla la segunda etapa de la [visión](../vision.md). Recoge solo lo acordado mientras se diseñaba la [etapa 1](1-lista-compartida.md); no tiene maqueta. Última revisión: 2026-12-24.

## Reglas acordadas

### Productos contados

En cada producto manda un solo dato, así el estado y el número no pueden contradecirse.

| Producto | Manda | Su fila en la despensa |
|---|---|---|
| Sin contar, lo normal | El estado | Al tocarla cambia de estado, como en la etapa 1 |
| Contado, se activa uno a uno | El número | Muestra «− 3 +» y no cambia de estado al tocarla |

- El estado de un producto contado sale del número: 0 es *no hay*, 1 es *queda poco* y 2 o más es *hay*.
- El número baja de uno en uno y se puede deshacer, para que un toque por error no lo deje a cero.
- Al tocar el número se corrige de golpe con una rueda, por ejemplo durante el repaso antes de comprar.
- Comprar suma y cocinar resta. Si no cuadra, manda lo que se ponga a mano.

### Qué se guarda en el congelador

- Admite preparados y también productos comprados. Cada entrada tiene sus paquetes o raciones y la fecha.
- Sacar un paquete resta uno.
- Un **preparado** se hace en casa, no se compra y pertenece a la familia. Una receta puede usarlo como ingrediente, por ejemplo un sofrito.
- Lo que se compra y también se hace en casa, como las croquetas, son un producto y un preparado distintos.
- Lo que se compra ya congelado, como los guisantes, es un producto normal con su estado.
- Las sobras que se comen al día siguiente no se registran.

### Congelar lo comprado

Lo que se compra y lo que se guarda son datos distintos: nunca se convierte el peso en paquetes.

1. Se compra una bandeja de 1 kg de cinta de lomo. Al terminar la compra pasa a *hay*.
2. Esa noche se cocina una parte, se pulsa «Congelar» y se indican 3 paquetes.
3. La despensa queda en *no hay* y el congelador en «Cinta de lomo: 3 paquetes, 24 de diciembre».

## Por concretar

- Qué suma una compra en un producto contado: «× 2» en huevos pueden ser 2 huevos o 2 docenas. Al terminar la compra debe poder corregirse.
- Cómo entran los preparados y las sobras en el congelador en un par de toques.
- Qué avisos se envían.
- La señal de éxito de la etapa.
