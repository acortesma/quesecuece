# Etapa 2: despensa y congelador

Saber qué hay en casa sin abrir la puerta, incluido lo cocinado y lo congelado.

Detalla la segunda etapa de la [visión](../vision.md). Recoge solo lo acordado mientras se diseñaba la [etapa 1](1-lista-compartida.md); no tiene maqueta. Última revisión: 2026-12-24.

## Reglas acordadas

### Una sola lista

La despensa reúne productos y preparados. El congelador no es un sitio aparte: es una fecha opcional en cualquiera de los dos.

| | Producto | Preparado |
|---|---|---|
| Ejemplo | Cinta de lomo | Carillas |
| De dónde sale | Se compra | Se cocina |
| Qué se ve | Su estado, o un número si se cuenta | Las raciones que quedan |
| Al acabarse | Pasa a *no hay* | Desaparece |

### Preparados

- Un preparado son las raciones que quedan de algo cocinado. No se compra, así que no pasa a la lista.
- Un toque resta una ración.
- En esta etapa solo lleva un nombre. En la etapa 3 se enlaza con su comida, que es la que explica cómo se hace.
- Una receta puede usarlo como ingrediente, por ejemplo un sofrito.
- Lo que se compra y también se hace en casa, como las croquetas, son un producto y un preparado distintos.
- Las sobras que se comen al día siguiente no se registran.

### Congelado

- «Congelar» solo guarda la fecha: «Cinta de lomo: hay, congelado el 24 de diciembre». No cambia el estado ni pide paquetes o peso.
- Un filtro muestra lo congelado, con lo más antiguo primero.
- La fecha se borra al acabarse. Si se compra más mientras queda algo congelado, se mantiene la antigua: hay una sola fila por producto.
- Lo que se compra ya congelado, como los guisantes, es un producto normal.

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

## Por concretar

- Qué suma una compra en un producto contado: «× 2» en huevos pueden ser 2 huevos o 2 docenas. Al terminar la compra debe poder corregirse.
- Cómo se añade un preparado en un par de toques, y qué pasa si se vuelve a cocinar cuando aún quedan raciones.
- Qué avisos se envían.
- La señal de éxito de la etapa.
