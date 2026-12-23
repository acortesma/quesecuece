# Etapa 1: lista compartida

Sustituir la nota y WhatsApp por una lista de la compra compartida, organizada por tiendas y conectada con la despensa.

Detalla la primera etapa de la [visión](../vision.md). Última revisión: 2026-12-23.

Cada regla pasa a [`docs/negocio/`](../README.md#dónde-va-cada-cosa) en la PR que la implementa.

**Señal de éxito:** un mes haciendo la compra sin la nota ni WhatsApp.

## Cómo se usa

1. **Durante la semana:** alguien se acuerda de algo, abre la app y lo añade en segundos.
2. **Antes de salir:** se repasa la despensa y se añade lo que falte.
3. **En la tienda:** se despliega su sección y se marca lo que se compra. Se puede abrir cualquier otra sección, en una o varias tiendas seguidas.
4. **Al terminar:** se pulsa «Terminar compra». Lo comprado pasa a la despensa como *hay* y lo no encontrado sigue en la lista.

## Pantalla de la lista

```text
[ + Añadir a la lista...          ]

▾ Mercadona                 4 de 7
   ☐ Arroz                     ···
     × 2
   ☐ Leche                     ···
     × 6
   ✓ Pan de molde              ···
   ✓ Pechuga de pollo          ···
   ✓ Plátanos                  ···
   ☐ Tomates                   ···
   ✓ Yogures                   ···
▸ Lidl                      0 de 5
▾ Cualquier tienda          0 de 2
   ☐ Huevos                    ···
   ☐ Papel de cocina           ···

[       Terminar compra (4)       ]
```

La referencia visual es la [maqueta navegable](https://claude.ai/artifact/N8BgFPWaWGPb7S62tSbX75), de acceso privado. Si no coincide con este documento, manda el documento.

## Reglas acordadas

### Lista

- La app se abre en la lista, con el campo de añadir a la vista.
- Al tocar el campo de añadir, antes de escribir, aparece lo que falta o queda poco en casa y aún no está en la lista.
- Al buscar un producto se ve su estado en la despensa.
- Los productos se ordenan alfabéticamente dentro de cada tienda y en las sugerencias al añadir.
- Admite productos que no son comida.
- La cantidad es un número opcional, sin unidad: según el producto puede indicar piezas, peso o envases. Se elige con una rueda, como la del temporizador del iPhone.
- Un producto nuevo entra como puntual en «Cualquier tienda», sin preguntar nada más. Después se puede cambiar su tienda o guardarlo en la despensa.

### Compra

- No hay que iniciar una compra: la lista ya es la pantalla inicial.
- Marcar y desmarcar solo cambia la lista; la despensa no se toca.
- Lo marcado se queda en su sitio, atenuado y tachado, hasta terminar. No se agrupa ni se esconde.
- «Terminar compra» pasa a la despensa todo lo marcado, por cualquiera de los dos, y lo retira de la lista.
- Antes de confirmar, «Terminar compra» resume qué pasa a la despensa y qué sigue en la lista. Después se puede deshacer durante unos segundos.
- Si se vuelve a abrir la app horas después con productos marcados, un aviso en la lista ofrece «Terminar compra» o «Todavía no».
- Las marcas se conservan hasta terminar. Una marca hecha sin cobertura que llegue después espera a la siguiente vez que se termine.

### Tiendas

- Cada tienda es una sección desplegable. Se pueden crear todas las que hagan falta.
- La tienda es un dato del producto: se asigna una vez y se recuerda. Si se cambia, la nueva pasa a ser la habitual; no hay cambios de tienda por una sola compra.
- Lo que no tiene tienda, o da igual dónde comprarlo, aparece una sola vez en «Cualquier tienda». Así no se compra dos veces.
- La sección indica dónde se suele comprar un producto. Si no está y se compra en otra tienda, se marca en su sección de siempre.

### Despensa

- Los productos tienen tres estados: *hay*, *queda poco* y *no hay*.
- Una compra puntual desaparece al gastarse, salvo que se guarde en la despensa.

### Uso en la tienda

- Al cambiar de app y volver, se recupera el mismo punto: secciones abiertas, posición y texto a medio escribir. Debe funcionar aunque iOS haya cerrado la app.
- Se puede marcar sin cobertura; los cambios se envían al recuperarla.
- Los dos miembros pueden marcar. Los cambios del otro llegan al abrir la app o cada cierto tiempo; no hace falta tiempo real ni control de duplicados entre personas.

### Dispositivos

- PWA instalada desde Safari en dos iPhone. Sin app nativa ni widgets.

### Acceso

- Cada miembro entra con su cuenta de Google. Solo se admiten los correos autorizados; no hay registro ni contraseñas propias.

## Se decide al diseñar la despensa

La maqueta de la despensa se prepara antes de programar su pantalla.

| Tema | Situación |
|---|---|
| Dónde se cambia la tienda de un producto | Previsto en su ficha de la despensa. En la maqueta está, de forma provisional, en las opciones del producto en la lista |
| Carga inicial de la despensa | Sin definir |

## Fuera de esta etapa

- Unidades en la despensa, congelador y avisos: etapa 2.
- Unidad de la cantidad, como peso o envases: más adelante, sin etapa asignada.
- Orden según el recorrido de la tienda y varias casas: etapa 5. Para el orden hay dos opciones: colocarlo a mano y recordarlo por producto y tienda, o aprenderlo del orden en que se marca.
