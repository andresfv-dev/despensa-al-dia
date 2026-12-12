# Propuesta de proyecto – Despensa al Día

Desarrollo de Aplicaciones Móviles · Universidad del Valle 2026-2

## 1. Integrantes

- Andrés Felipe Velásquez Moreno - 2459534
- Daniela Restrepo Cárdenas - 2459527

## 2. Problema y usuario

Las tiendas de barrio pequeñas venden productos vencidos porque no llevan control de las fechas de vencimiento. El tendero recibe pedidos de varios proveedores, acomoda la mercancía y confía en su memoria. Cuando un producto vence en el estante, se vende sin que nadie lo note.

Esto trae pérdidas, quejas de clientes y riesgo para la salud de quien compra.

**Usuario:** el dueño o encargado de una tienda de barrio pequeña, que maneja la tienda solo o con una persona más y usa un celular Android. No tiene un sistema de inventario.

## 3. Objetivo

Que el tendero registre en segundos los productos que recibe, con su fecha de vencimiento, y que la app le avise antes de que se venzan. Así puede retirarlos o devolverlos al proveedor antes de venderlos.

La app no es un sistema de inventario ni de ventas. Solo responde una pregunta: **¿qué se me va a vencer?**

## 4. Recorrido principal

El recorrido ocurre cuando llega un pedido del proveedor y el tendero acomoda la mercancía:

1. El tendero abre la app y ve la pantalla **Por vencer**. Toca **Registrar llegada**.
2. Escribe el código de barras del producto o busca por nombre (por ejemplo, "leche").
3. La app consulta la API de Open Food Facts y muestra los resultados con nombre, marca y foto.
4. El tendero selecciona un producto y la app muestra su detalle.
5. Ingresa la **fecha de vencimiento** y la **cantidad** del lote, y lo guarda.
6. El lote aparece en **Por vencer**, ordenado por fecha y con una etiqueta de estado ("OK", "Vence en 2 días", "VENCIDO").
7. Cuando el lote se vende o se retira, el tendero cambia su estado desde el detalle del lote.

Un **lote** es un producto con una fecha de vencimiento y una cantidad. La misma leche puede tener dos lotes si llegó con dos fechas distintas.

Si no hay conexión, la app lo explica y no permite buscar productos nuevos. La lista **Por vencer** sigue disponible con los datos guardados en el celular.

La consulta a la API tiene tres salidas: producto encontrado, no encontrado o sin conexión. Solo la primera lleva al registro del lote.

## 5. Acciones y reglas de negocio

**Acciones del usuario:**

1. **Registrar un lote:** elegir un producto de la API e ingresar su fecha de vencimiento y su cantidad.
2. **Cambiar el estado de un lote:** Disponible → Agotado (se vendió todo), Retirado (se sacó del estante) o Devuelto al proveedor.
3. **Editar la fecha o la cantidad** de un lote ya registrado.

**Reglas de negocio:**

- **Regla 1:** no se puede registrar un lote que vence hoy o antes: la fecha de vencimiento debe ser posterior a hoy. La app muestra: *"Este producto vence hoy o ya venció. Revisa el empaque."*
- **Regla 2:** un lote vencido no se puede marcar como *Agotado*; solo como *Retirado* o *Devuelto al proveedor*. La app muestra: *"Este producto ya venció; no debería venderse."*

## 6. Pantallas previstas

| Pantalla | Qué puede hacer el usuario |
| --- | --- |
| Por vencer (inicio) | Ver sus lotes ordenados por fecha, con etiqueta de estado en texto y color. Ir a registrar una llegada. |
| Buscar producto | Escribir un código de barras o un nombre y ver los resultados de la API. Ver mensajes de "Buscando…", "Sin resultados" o "Sin conexión". |
| Detalle del producto y registro | Ver nombre, marca, foto y cantidad del producto. Ingresar fecha de vencimiento y cantidad, y guardar el lote. |
| Detalle del lote | Ver los datos del lote y cambiar su estado o editar fecha y cantidad. |

Todas las pantallas tienen un botón para volver y un título que indica dónde está el usuario.

## 7. Servicio externo: Open Food Facts

Usaremos [Open Food Facts](https://openfoodfacts.github.io/openfoodfacts-server/api), una base de datos abierta y gratuita de productos alimenticios. No requiere registro ni clave, así que no hay credenciales que proteger en el repositorio.

**Consultas previstas:**

- Por código de barras: `GET https://world.openfoodfacts.org/api/v2/product/{codigo}.json?fields=code,product_name,brands,image_front_url,quantity`
- Por nombre: `GET https://world.openfoodfacts.org/cgi/search.pl?search_terms={texto}&json=1&page_size=20`

**Información que obtenemos:** código, nombre, marca, cantidad (ej. "1100 ml") y foto del producto.

**Respuesta exitosa y error:** si el producto existe, la respuesta trae `"status": 1` y los datos en `product`. Si no existe, trae `"status": 0` y la app muestra "Producto no encontrado". Si no hay conexión o el servicio falla, la app muestra un mensaje y permite reintentar.

**Viabilidad en Colombia:** verificamos que hay productos de marcas típicas de tienda, por ejemplo [Leche Colanta 1100 ml](https://co.openfoodfacts.org/producto/7702129006132/leche-colanta) (7702129006132), [Salchicha Zenú](https://world.openfoodfacts.org/product/7701101261521/salchicha-zenu) (7701101261521), [Pan Blanco Bimbo](https://world.openfoodfacts.org/product/7705326002303/pan-blanco-bimbo) (7705326002303), [Yogurt Alpina](https://co.openfoodfacts.org/producto/7702001042012/yogurt-alpina) (7702001042012) y [Chocoramo](https://world.openfoodfacts.org/product/7702914596794/chocoramo-ramo) (7702914596794).

## 8. Información guardada en el dispositivo

Cada lote se guarda en el celular con Room, para que la lista se recupere al cerrar y abrir la app, incluso sin internet.

| Dato | Origen |
| --- | --- |
| Código de barras, nombre, marca, URL de la foto | API (se copian al guardar) |
| Fecha de vencimiento | Tendero |
| Cantidad | Tendero |
| Estado: Disponible, Agotado, Retirado o Devuelto | Tendero |
| Fecha de registro | App |

Copiamos el nombre y la marca al guardar para que **Por vencer** no dependa de la API. Una capa de repositorio decidirá qué datos vienen de la API y cuáles de Room.

## 9. Capacidad del dispositivo y trabajo diferido

**Notificaciones (capacidad principal):** cada mañana, antes de abrir la tienda, la app avisa cuántos lotes vencen en los próximos días (ej. *"3 productos vencen esta semana"*). En Android 13 o superior pediremos el permiso de notificaciones cuando el tendero registre su primer lote, explicando para qué sirve. Si lo rechaza, la app sigue funcionando y la pantalla **Por vencer** muestra las alertas al abrirla.

**Trabajo diferido (WorkManager):** una tarea periódica diaria revisa los lotes guardados en Room y lanza la notificación. Tiene sentido fuera de la interacción inmediata porque el tendero no debería tener que abrir la app para enterarse.

**Cámara (opcional):** escanear el código de barras en lugar de escribirlo. Si el permiso se rechaza, el código se escribe a mano.

## 10. Límites de la propuesta

No desarrollaremos durante el curso:

- Registro de ventas, precios o caja.
- Control completo de inventario (stock mínimo, pedidos).
- Gestión de proveedores.
- Varias tiendas, cuentas de usuario o inicio de sesión.
- Sincronización en la nube o entre celulares.
- Agregar o editar productos en la base de datos de Open Food Facts.

## 11. Dudas y dificultades

- **Cobertura de productos:** Open Food Facts es colaborativa y no tiene todos los productos colombianos (por ejemplo, pan de panadería local o marcas regionales). Proponemos permitir escribir el nombre a mano cuando el producto no aparezca. ¿Es aceptable?
- **Búsqueda por nombre:** la documentación indica que la búsqueda por texto en `/cgi/search.pl` es heredada (*legacy*). ¿Podemos usarla, o basta con la consulta por código de barras?
- **Límites de uso:** la API permite 15 consultas por minuto para productos y 10 para búsquedas. Buscaremos solo al tocar un botón, no con cada letra.
- **Datos incompletos:** algunas fichas no tienen marca o cantidad. Tendremos que manejar esos campos como opcionales.
- **Capacidad del dispositivo:** nos comprometemos con las notificaciones. La cámara para escanear códigos queda como mejora opcional si el tiempo alcanza. ¿Es suficiente con las notificaciones?

## 12. Decisiones tomadas

Respuestas a las preguntas de la asesoría de la Fase 4. Consultar antes de empezar la Fase 5.

1. **Un producto que vence hoy no se puede vender.** La Regla 1 rechaza la fecha de hoy y las anteriores (`validarFechaVencimiento` usa `isAfter(hoy)` en `domain/Reglas.kt`).
2. **`LoteViewModel` compartido entre Por vencer y Detalle del lote.** Seguimos el patrón de la clase de ViewModel: la lista vive en el ViewModel con `mutableStateOf` y `private set`, las pantallas la leen y piden los cambios con funciones (como `toggleFavorite` con `map` y `copy`), y se obtiene con `viewModel()`. El ejemplo de clase usa el ViewModel en una sola pantalla; compartirlo entre dos destinos del NavHost (crearlo afuera del `NavHost`) es decisión nuestra para que un cambio de estado en el detalle se vea al volver a la lista. La profesora no lo ha objetado; debemos poder explicar por qué lo hicimos así.
