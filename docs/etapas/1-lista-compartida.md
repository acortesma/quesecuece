# Etapa 1: lista compartida

Sustituir la nota y WhatsApp por una lista de la compra compartida, organizada por tiendas y conectada con la despensa.

Detalla la primera etapa de la [visión](../vision.md). Última revisión: 2027-01-02.

Cada regla pasa a [`docs/negocio/`](../README.md#dónde-va-cada-cosa) en la PR que la implementa.

**Señal de éxito:** un mes haciendo la compra sin la nota ni WhatsApp.

## Cómo se usa

1. **Durante la semana:** alguien se acuerda de algo, abre la app y lo añade en segundos.
2. **Antes de salir:** se repasa la despensa y se añade lo que falte.
3. **En la tienda:** se despliega su sección y se marca lo que se compra. Se puede abrir cualquier otra sección, en una o varias tiendas seguidas.
4. **Al terminar:** se pulsa «Terminar compra». Lo comprado pasa a la despensa como *hay* y lo no encontrado sigue en la lista.

## Pantallas

Dos pestañas, **Lista** y **Despensa**. La referencia visual es la [maqueta navegable](https://claude.ai/artifact/N8BgFPWaWGPb7S62tSbX75), de acceso privado. Si no coincide con este documento, manda el documento.

### Pantalla de la lista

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

### Pantalla de la despensa

```text
[ Buscar o añadir...              ]
[ Solo lo que falta o queda poco  ]

Aceite de oliva    [ Añadir ]      ···
◐ Queda poco
Arroz              [ En la lista ] ···
◐ Queda poco
Atún               [ Añadir ]      ···
○ No hay
Lentejas           [ Añadir ]      ···
● Hay en casa
```

Con la despensa vacía:

```text
[ Buscar o añadir...              ]

  Empieza con tu nota

  Pega aquí lo que soléis tener en
  casa, un producto por línea.
  Entrará como «Hay en casa» y
  luego cambias lo que falte.

  ┌─────────────────────────────┐
  │ Arroz                       │
  │ Leche                       │
  └─────────────────────────────┘

  [     Guardar 2 productos     ]
```

Sin conexión:

```text
[ Buscar...                       ]
[ Solo lo que falta o queda poco  ]
Sin conexión. Puedes consultar,
pero no cambiar.    [ Reintentar ]

Aceite de oliva    [ Añadir ]      ···
◐ Queda poco
```

## Reglas acordadas

### Lista

- La app se abre en la lista, con el campo de añadir a la vista.
- Al tocar el campo de añadir, antes de escribir, aparece lo que falta o queda poco en casa y aún no está en la lista.
- Al buscar un producto se ve su estado en la despensa.
- Los productos se ordenan alfabéticamente dentro de cada tienda y en las sugerencias al añadir.
- Admite productos que no son comida.
- La cantidad es un número opcional, sin unidad: según el producto puede indicar piezas, peso o envases. Se elige con una rueda, como la del temporizador del iPhone.
- Todo lo que se añade es algo que se suele tener. Si no estaba en la despensa, entra también en ella como *no hay*, y en la lista aparece en «Cualquier tienda» hasta que se elija otra. No hay compras puntuales: lo ocasional no se apunta.
- En las opciones de un producto de la lista se cambia la cantidad o se quita de la lista.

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
- Cada casa asigna una vez la tienda habitual de un producto y se recuerda. Se cambia en su ficha de la despensa y la nueva pasa a ser la habitual; no hay cambios de tienda por una sola compra.
- Lo que no tiene tienda, o da igual dónde comprarlo, aparece una sola vez en «Cualquier tienda». Así no se compra dos veces.
- La sección indica dónde se suele comprar un producto. Si no está y se compra en otra tienda, se marca en su sección de siempre.

### Despensa

- Los productos tienen tres estados: *hay*, *queda poco* y *no hay*. Al tocar un producto pasa al siguiente.
- Los productos se ordenan alfabéticamente.
- Un producto añadido desde la despensa entra como *hay*. Si ya estaba, no se duplica, no cambia de estado ni da error: la app muestra el que hay.
- Cada producto tiene un botón para añadirlo a la lista. Cambiar el estado nunca lo añade por sí solo: que algo se acabe no significa que se quiera volver a comprar.
- Un filtro deja solo lo que falta o queda poco. Lo que cambie de estado sigue a la vista mientras el filtro esté puesto.
- La ficha de un producto permite cambiar su tienda habitual o quitarlo de la despensa. Al quitarlo sale también de la lista. Se puede deshacer.
- **Carga inicial:** con la despensa vacía se pega la nota actual, un producto por línea. Todo entra como *hay* y después se cambia lo que falte.
  - El botón indica cuántos productos se van a guardar, sin contar líneas vacías ni repetidas.
  - Se guarda sin un repaso previo. Solo se pregunta por los nombres que se parecen a otro: al final, uno detrás de otro.
  - También se puede empezar añadiendo productos de uno en uno.
- **Mientras carga:** se ve al instante la última despensa guardada en el móvil, con el aviso «Actualizando...». Lo que haya cambiado se actualiza en su sitio.
  - La primera vez en un móvil no hay copia: se ven filas grises y, si pasan unos 3 segundos, un texto avisa de que está tardando.
  - La carga inicial solo aparece cuando el servidor confirma que la despensa está vacía.
- **Sin conexión:** la despensa se puede ver, buscar y filtrar, pero no cambiar. Un aviso lo indica y la pantalla se actualiza sola al recuperar la conexión.
  - Si no hay copia en el móvil, se explica que no se ha podido cargar y se ofrece «Reintentar».
  - Si un cambio no se puede guardar, el producto vuelve a su estado anterior y la app avisa. En la carga inicial se conserva el texto pegado.

### Productos y catálogo

- Hay un **catálogo global** de alimentos básicos, iguales para todos, como huevos o pepinos. Es una lista corta que mantenemos nosotros y no se edita desde la app.
- Lo que se escribe y no está en el catálogo se crea como **producto propio** de la familia, por ejemplo «Kéfir de cabra». Ninguna otra familia lo ve.
- La despensa y la lista de cada casa apuntan al mismo producto; no guardan cada una su texto. Las recetas harán lo mismo.
- Al buscar sale primero lo de la despensa y después lo del catálogo. La búsqueda funciona sin cobertura.
- Al comparar nombres se ignoran mayúsculas, tildes y espacios de más: «platanos» es «Plátanos». La ñ es otra letra, no una n con tilde: ante «pina», la app pregunta «¿Es Piña?».
- Si un nombre nuevo se parece mucho a otro, por singular, plural o una errata, la app pregunta «¿Es Tomates?» antes de crearlo. Nunca los une en silencio.

### Uso en la tienda

- Al cambiar de app y volver, se recupera el mismo punto: secciones abiertas, posición y texto a medio escribir. Debe funcionar aunque iOS haya cerrado la app.
- Se puede marcar sin cobertura; los cambios se envían al recuperarla.
- Los dos miembros pueden marcar. Los cambios del otro llegan al abrir la app o cada cierto tiempo; no hace falta tiempo real ni control de duplicados entre personas.

### Dispositivos

- PWA instalada desde Safari en dos iPhone. Sin app nativa ni widgets.

### Acceso

- Cada miembro entra con su cuenta de Google. Solo se admiten los correos autorizados; no hay registro ni contraseñas propias.
- **Al entrar:** mientras conecta, el botón no se puede volver a pulsar y, si pasan unos 3 segundos, un texto avisa de que está tardando. Si falla, se puede reintentar. Cancelar en Google devuelve a la pantalla de entrar, sin error.
- **Correo no autorizado:** se muestra con qué correo se ha entrado y se ofrece «Probar con otra cuenta», que siempre deja elegir. De ese correo no se guarda nada.
- **Duración:** la sesión dura 90 días desde el último uso.
- **Sesión caducada:** nunca interrumpe la compra. Un aviso ofrece «Entrar»; mientras tanto se puede seguir marcando, y las marcas se envían al volver a entrar.
  - «Terminar compra» espera a que se entre, y la despensa solo se puede consultar.
  - Si se entra con otra cuenta, las marcas pendientes no se envían con ella: la app avisa y solo las descarta si se confirma.
- **Cerrar sesión:** un icono de cuenta, en la lista y en la despensa, abre un panel con el correo y «Cerrar sesión».
  - Al cerrarla se borra la copia guardada en ese móvil.
  - Si hay marcas sin enviar, antes avisa de que se perderían.

## Fuera de esta etapa

- Unidades en la despensa, preparados, congelador y avisos: [etapa 2](2-despensa-y-congelador.md).
- Unidad de la cantidad, como peso o envases: más adelante, sin etapa asignada.
- Orden según el recorrido de la tienda y varias casas: etapa 5. Para el orden hay dos opciones: colocarlo a mano y recordarlo por producto y tienda, o aprenderlo del orden en que se marca.
