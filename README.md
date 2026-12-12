# Despensa al Día

Aplicación Android para tiendas de barrio: el tendero registra los productos que le llegan con su fecha de vencimiento, y la app le muestra qué se va a vencer y le avisa cada mañana, para que los retire o los devuelva al proveedor antes de venderlos.

La app responde una sola pregunta: **¿qué se me va a vencer?** No es un sistema de inventario ni de ventas.

Proyecto final de Desarrollo de Aplicaciones para Dispositivos Móviles · Universidad del Valle 2026-2.

| Integrante | Código |
| --- | --- |
| Andrés Felipe Velásquez Moreno | 2459534 |
| Daniela Restrepo Cárdenas | 2459527 |

La propuesta original aprobada está en [docs/propuesta.md](docs/propuesta.md).

El diseño de las pantallas lo hizo Daniela en Figma: [ver el diseño en Figma](https://www.figma.com/design/DYzfKsD5h4yvQNF9VsrDUz/Aplicaciones-Moviles?node-id=0-1&t=ODkoicFLOLIprLvS-1).

---

## Capturas

| Por vencer | Buscar producto | Registrar lote (desde la API) |
| --- | --- | --- |
| <img src="docs/capturas/01-por-vencer.jpg" width="240" alt="Por vencer con la alerta, el resumen, los filtros y la lista de lotes"> | <img src="docs/capturas/02-buscar.jpg" width="240" alt="Buscar producto por código de barras"> | <img src="docs/capturas/03-registrar-lote.png" width="240" alt="Registrar lote con el producto encontrado en Open Food Facts"> |

| Registro manual | Sin conexión | Detalle de un lote por vencer |
| --- | --- | --- |
| <img src="docs/capturas/04-registro-manual.jpg" width="240" alt="Registro manual de un producto que no está en la API"> | <img src="docs/capturas/05-sin-conexion.png" width="240" alt="Mensaje de sin conexión con reintentar y ver mis lotes"> | <img src="docs/capturas/06-detalle-por-vencer.jpg" width="240" alt="Detalle de un lote que vence en 2 días, con aviso y cambio de estado"> |

| Detalle de un lote al día | Permiso de notificaciones concedido | Foto del producto en Por vencer |
| --- | --- | --- |
| <img src="docs/capturas/07-detalle-al-dia.jpg" width="240" alt="Detalle de un lote al día"> | <img src="docs/capturas/09-permiso-notificaciones.jpg" width="240" alt="Ajustes del celular: notificaciones permitidas para la app"> | <img src="docs/capturas/10-foto-en-lista.png" width="240" alt="Lote de leche con la foto del empaque descargada de Open Food Facts"> |

**Notificación diaria** (celular real, durante una prueba del aviso):

<img src="docs/capturas/08-notificacion.png" width="480" alt="Notificación Revisa tu despensa: Prueba, 2 productos vencen esta semana">


---

## Requisitos de ejecución

- Celular o emulador con **Android 8.0 (API 26) o superior**.
- **Internet** solo para buscar productos nuevos. Todo lo demás funciona sin conexión.
- Para compilar: **Android Studio** reciente (el proyecto usa AGP 9.4.1, Kotlin 2.2.10 y compileSdk/targetSdk 37). Android Studio trae su propio JDK; no hay que instalar nada más.

## Configuración

No hay nada que configurar:

- **Open Food Facts no necesita clave ni registro**, así que el repositorio no tiene credenciales.
- La base de datos (Room) se crea sola la primera vez que se abre la app.
- El aviso diario se programa solo al abrir la app.

## Instalar la versión instalable (APK)

1. Descargar `Velasquez_Restrepo.apk` desde la sección **Releases** del repositorio.
2. Abrirlo en el celular. Si Android lo pide, permitir **instalar apps de orígenes desconocidos** para el navegador o el gestor de archivos.
3. Abrir **Despensa al Día**.

## Abrir y ejecutar el proyecto

1. Clonar el repositorio: `git clone https://github.com/andresfv-dev/despensa-al-dia.git`
2. En Android Studio: **File → Open** y elegir la carpeta `despensa-al-dia`.
3. Esperar a que termine **Gradle Sync**.
4. Elegir un emulador o un celular conectado y darle **Run ▶**.

Pruebas unitarias: clic derecho en `app/src/test` → **Run 'Tests in…'**, o en la terminal `./gradlew testDebugUnitTest`.

---

## Pasos para probar el recorrido

Códigos de barras de prueba que sí están en Open Food Facts:

| Producto | Código |
| --- | --- |
| Leche Colanta 1100 ml | `7702129006132` |
| Yogurt Alpina | `7702001042012` |
| Salchicha Zenú | `7701101261521` |
| Pan Blanco Bimbo | `7705326002303` |

### 1. Registrar un lote desde la API (recorrido principal)

1. En **Por vencer**, tocar **Registrar llegada**.
2. Escribir `7702129006132` y tocar **Buscar producto**. Mientras consulta se ve **"Buscando…"**.
3. La app abre **Registrar lote** con el nombre, la marca y la cantidad que vienen de la API.
4. Escribir la fecha de vencimiento como `dd/mm/aaaa` (por ejemplo, una fecha dentro de 3 días) y las unidades.
5. Tocar **Guardar lote**. En Android 13 o superior, con el primer lote aparece antes una explicación y luego el permiso de notificaciones.
6. El lote aparece en **Por vencer** con la etiqueta **"Vence en 3 días"**.

### 2. Producto que no está en la API → registro manual

1. Buscar un código que no exista, por ejemplo `7709876543210`.
2. La app muestra **"No encontramos ese producto"**.
3. Tocar **Registrar producto manualmente**, escribir el nombre (por ejemplo, "Pan de panadería") y la fecha, y guardar.

La profesora aprobó el registro manual para productos que Open Food Facts no tiene, como el pan de panadería o las marcas locales.

### 3. Sin conexión

1. Activar el **modo avión** y buscar cualquier código.
2. La app muestra **"Sin conexión"**, con **Reintentar conexión** y **Ver mis lotes guardados**.
3. **Por vencer** sigue mostrando los lotes guardados en el celular.
4. Quitar el modo avión y tocar **Reintentar conexión**: repite la última búsqueda.

### 4. Cambiar el estado y editar un lote

1. En **Por vencer**, tocar un lote para abrir el **Detalle**.
2. Elegir **Agotado**, **Retirado** o **Devuelto** y tocar **Guardar estado**. El lote sale de la lista de disponibles.
3. Desde el detalle, **Editar** permite cambiar la fecha o la cantidad.

### 5. Reglas de negocio

- **Regla 1:** registrar un lote con fecha de hoy o anterior → la app no lo guarda y muestra *"Este producto vence hoy o ya venció. Revisa el empaque."*
- **Regla 2:** en un lote vencido, la opción **Agotado** no está disponible: solo se puede marcar como **Retirado** o **Devuelto**. La app muestra *"Este producto ya venció; no debería venderse."*

### 6. Datos guardados

Cerrar la app por completo (quitarla de recientes) y volver a abrirla: los lotes y sus estados siguen ahí.

### 7. Aviso diario

- Cada día, alrededor de las **7:00 a. m.**, llega la notificación **"Revisa tu despensa"** con un texto como *"1 producto ya venció y 2 productos vencen esta semana."* Al tocarla se abre Por vencer.
- Si no hay nada vencido ni por vencer en los próximos 7 días, no se envía notificación.
- Si se rechaza el permiso, la app sigue funcionando y **Por vencer** muestra la misma alerta arriba de la lista.
- Para probarlo sin esperar a la mañana: cambiar `HORA_DEL_AVISO` en `notificaciones/AvisoDiario.kt` a la hora siguiente, desinstalar y volver a instalar la app (el aviso ya programado conserva su hora), y esperar.

---

## Cómo está construida

### Qué viene de la API y qué decide el usuario

| Dato | Origen | Dónde se guarda |
| --- | --- | --- |
| Código de barras, nombre, marca, cantidad del empaque, URL de la foto | Open Food Facts (se copian al guardar) | Room |
| Fecha de vencimiento y unidades | El tendero | Room |
| Estado: Disponible, Agotado, Retirado o Devuelto | El tendero | Room |
| Fecha de registro | La app | Room |

Los datos del producto se copian al guardar, así **Por vencer no depende de la API** y funciona sin internet.

### Capas

```
Pantallas (Compose)  →  ViewModel  →  Repositorio  →  Room (local) / Retrofit (Open Food Facts)
```

| Capa | Archivos |
| --- | --- |
| Pantallas | `ui/porvencer`, `ui/buscar`, `ui/registro`, `ui/detalle`, `ui/editar` y componentes reutilizables en `ui/components` |
| Estado | `LoteViewModel` (lotes guardados) y `BuscarViewModel` (estado de la búsqueda y producto encontrado) |
| Repositorios | `LoteRepository` (solo Room) y `ProductoRepository` (solo Open Food Facts) |
| Datos | `data/local` (Room: `LoteEntity`, `LoteDao`, `DespensaDatabase`) y `data/remote` (Retrofit: `OpenFoodFactsApi`, `ProductoDto`) |
| Reglas | `domain/Reglas.kt`, `domain/Vencimiento.kt`, `domain/Alerta.kt` (lógica sin Android, con pruebas) |
| Navegación | `navigation/DespensaNavHost.kt` |
| Aviso diario | `notificaciones/AvisoDiario.kt` y `notificaciones/AvisoDiarioWorker.kt` |

### Flujo de un evento (ejemplo: guardar un lote)

1. El tendero toca **Guardar lote**. La pantalla valida la fecha (Regla 1) y llama a `onGuardar`.
2. El `DespensaNavHost` llama a `loteViewModel.registrarLote(...)`.
3. El ViewModel, en una corrutina, le pide al `LoteRepository` que inserte el lote y este se lo pasa al `LoteDao` de Room.
4. Room avisa que la tabla cambió. El `Flow` de lotes emite la lista nueva y el ViewModel la expone como `StateFlow`.
5. **Por vencer** escucha esa lista con `collectAsStateWithLifecycle` y Compose redibuja con el lote nuevo.

### Servicio externo: Open Food Facts

- **Documentación:** <https://openfoodfacts.github.io/openfoodfacts-server/api/>
- **Consulta:** `GET https://world.openfoodfacts.org/api/v2/product/{codigo}?fields=product_name,brands,quantity,image_front_small_url`
- **Cliente:** Retrofit + Gson con un `User-Agent` que identifica la app (lo pide Open Food Facts) y 10 s de espera máxima.
- **Foto del producto:** el JSON solo trae la dirección (`image_front_small_url`); **Coil** descarga la imagen aparte, con el mismo `User-Agent` y hasta 30 s de espera, porque el servidor de imágenes a veces tarda más que el de datos. Mientras carga, si falla o si el lote es de registro manual (sin foto), se ve la inicial del producto y el resto de la tarjeta no cambia. Coil guarda la foto en el celular, así que se sigue viendo sin internet.

| Respuesta | Cómo se representa | Qué ve el usuario |
| --- | --- | --- |
| `status: 1` y el producto tiene nombre | `ResultadoBusqueda.Encontrado(producto)` | Pasa a **Registrar lote** |
| `status: 0`, HTTP 404 o el producto no tiene nombre | `ResultadoBusqueda.NoEncontrado` | "No encontramos ese producto" y la opción de registrarlo a mano |
| Sin internet, tiempo agotado o error del servidor | `ResultadoBusqueda.SinConexion` | "Sin conexión", con Reintentar y Ver mis lotes guardados |

### Capacidad del dispositivo y trabajo diferido

- **Notificaciones:** aviso diario de los lotes vencidos y por vencer. Es la capacidad principal: el tendero no debería tener que abrir la app para enterarse.
- **WorkManager:** un trabajo periódico (`AvisoDiarioWorker`) revisa Room cada día a las 7:00 a. m. y lanza la notificación, aunque la app esté cerrada o el celular se haya reiniciado.
- **Permiso `POST_NOTIFICATIONS` (Android 13+):** se pide al guardar el primer lote, después de explicar en pantalla para qué sirve. Si se rechaza, la alerta sigue en Por vencer.

| Permiso | Para qué | Cuándo se pide |
| --- | --- | --- |
| `INTERNET` | Buscar productos en Open Food Facts | Lo concede Android al instalar |
| `POST_NOTIFICATIONS` | Aviso diario | Al guardar el primer lote (solo Android 13+) |

### Accesibilidad

- El estado de cada lote se muestra **en texto** ("Vence en 3 días", "VENCIDO", "AL DÍA"), además del color.
- Los botones de solo ícono tienen descripción para TalkBack (por ejemplo, "Volver", "Quitar una unidad", "Agregar una unidad").
- Los campos tienen etiqueta visible y texto de ayuda o de error debajo.

---

## Decisiones tomadas

1. **Un producto que vence hoy cuenta como vencido.** La Regla 1 rechaza la fecha de hoy y las anteriores (`validarFechaVencimiento` en `domain/Reglas.kt`). Lo pidió definir la profesora.
2. **`LoteViewModel` compartido entre pantallas.** Se crea fuera del `NavHost` para que un cambio hecho en el detalle se vea al volver a la lista. `BuscarViewModel` también se comparte entre Buscar y Registrar lote, porque Registrar usa el producto que encontró Buscar.
3. **Búsqueda solo por código de barras.** La profesora sugirió empezar por código de barras y dejar la búsqueda por nombre como ampliación.
4. **Registro manual** cuando el producto no está en la API, aprobado por la profesora.
5. **Se copian los datos del producto en Room** al guardar, para que Por vencer funcione sin internet.
6. **Aviso a las 7:00 a. m., ventana de 7 días** y solo con lotes Disponibles. Si no hay nada que avisar, no se envía notificación. Por vencer y la notificación usan la misma función (`mensajeDeAlerta`), así dicen lo mismo.
7. **El permiso de notificaciones se pide con el primer lote** y no al abrir la app, para que el tendero entienda para qué sirve.
8. **Room guarda la dirección de la foto, no la imagen.** La imagen la descarga y la guarda Coil en su caché; así la base de datos queda liviana.

La documentación detallada de las notificaciones está en el documento de notificaciones del equipo.

---

## Pruebas

**Pruebas unitarias (19, todas pasan)** en `app/src/test`:

| Archivo | Qué comprueba |
| --- | --- |
| `ReglasTest` (8) | "Vence hoy" cuenta como vencido, Regla 1 (ayer, hoy y mañana) y Regla 2 (estados permitidos para un lote vencido, que vence hoy o vigente) |
| `AlertaTest` (6) | El texto de la alerta: sin lotes, lotes lejanos, solo vencidos, solo por vencer, ambos, y que los lotes no disponibles no cuentan |
| `LoteViewModelTest` (4) | Lista vacía al inicio, registrar, cambiar estado y editar un lote, con un DAO falso |

**Pruebas manuales** en emulador (Android API 37) con la API real: búsqueda encontrada, no encontrada, sin conexión, reintentar, volver desde Registrar, registro completo, aviso diario con y sin permiso, foto del producto en Registrar lote y en Por vencer, también sin conexión.

---

## Participación

| Integrante | Aportes principales |
| --- | --- |
| Andrés | Configuración inicial y estructura de carpetas, pantalla Por vencer, componentes reutilizables, pantallas de detalle, editar, registro manual y buscar, navegación entre ellas, Room (entidad, converters, DAO, base de datos y repositorio), `LoteViewModel` con Room, integración con Open Food Facts (Retrofit, `ProductoRepository`, `BuscarViewModel`), foto del producto con Coil |
| Daniela | Diseño de las pantallas en [Figma](https://www.figma.com/design/DYzfKsD5h4yvQNF9VsrDUz/Aplicaciones-Moviles?node-id=0-1&t=ODkoicFLOLIprLvS-1), tema con los colores del Figma, ViewModel y Navigation iniciales, reglas de negocio y sus pruebas, `LoteViewModel` como fuente única de los lotes, NavHost, Registrar lote, alertas en Por vencer, aviso diario con WorkManager y notificaciones con su permiso, integración final de las ramas |

Cada cambio se hizo en una rama propia y entró a `main` mediante un pull request revisado por el otro integrante.

---

## Limitaciones y trabajo futuro

- **Búsqueda por nombre** (ampliación sugerida por la profesora).
- **Escanear el código con la cámara**, en lugar de escribirlo.
- **El aviso no llega a la hora exacta:** WorkManager puede retrasarlo unos minutos si el celular está ahorrando batería.
- La app no es un sistema de inventario, ventas ni proveedores (ver los límites en la [propuesta](docs/propuesta.md)).
