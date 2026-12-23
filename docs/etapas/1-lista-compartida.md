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
   ☐ Leche
   ☐ Tomates
   ☐ Arroz
   ✓ 4 comprados
▸ Lidl                      0 de 5
▾ Cualquier tienda          0 de 2
   ☐ Huevos
   ☐ Papel de cocina
```

Es la propuesta de partida, no el diseño final.

## Reglas acordadas

### Lista

- La app se abre en la lista, con el campo de añadir a la vista.
- Al buscar un producto se ve su estado en la despensa.
- Admite productos que no son comida.
- La cantidad es un texto opcional, como «2 paquetes».
- Un producto nuevo entra como puntual y se puede guardar en la despensa.

### Compra

- No hay que iniciar una compra: la lista ya es la pantalla inicial.
- Marcar y desmarcar solo cambia la lista; la despensa no se toca.
- «Terminar compra» pasa a la despensa todo lo marcado, por cualquiera de los dos, y lo retira de la lista.
- Las marcas se conservan hasta terminar. Una marca hecha sin cobertura que llegue después espera a la siguiente vez que se termine.

### Tiendas

- Cada tienda es una sección desplegable. Se pueden crear todas las que hagan falta.
- La tienda se asigna una vez por producto y se recuerda.
- Lo que no tiene tienda, o da igual dónde comprarlo, aparece una sola vez en «Cualquier tienda». Así no se compra dos veces.
- La sección indica dónde se suele comprar un producto; se puede marcar desde cualquier tienda.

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

## Se decide con la demo

La demo se prepara antes de programar la pantalla.

| Tema | Opciones |
|---|---|
| Producto no encontrado | Abrir la otra sección o pasarlo de tienda por una vez |
| Olvidar «Terminar compra» | Propuesta: recordarlo al volver a abrir la app horas después |
| Carga inicial de la despensa | Sin definir |

## Fuera de esta etapa

- Unidades en la despensa, congelador y avisos: etapa 2.
- Orden por pasillos y varias casas: etapa 5.
