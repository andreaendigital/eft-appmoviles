# 🍕 PizzeriaApp — Sistema de Gestión de Pedidos

> **Examen Final — Desarrollo Móvil**  
> DUOC UC · Analista Programador · Semestre 2024  
> Lenguaje: **Kotlin** · Entorno: **Android Studio** · Arquitectura: **MVVM**
> 🎬 **Link Video:** [https://youtu.be/pWKud791jUc](https://youtu.be/pWKud791jUc)

---

## Índice

1. [Descripción del Proyecto](#1-descripción-del-proyecto)
2. [Arquitectura del Sistema](#2-arquitectura-del-sistema)
3. [Estructura del Proyecto](#3-estructura-del-proyecto)
4. [Paso 1 — Sistema de Autenticación](#4-paso-1--sistema-de-autenticación)
5. [Paso 2 — Gestión de Entidades](#5-paso-2--gestión-de-entidades)
6. [Paso 3 — Gestión de Eventos](#6-paso-3--gestión-de-eventos)
7. [Paso 4 — Sistema de Notificaciones](#7-paso-4--sistema-de-notificaciones)
8. [Paso 5 — Interfaz de Usuario](#8-paso-5--interfaz-de-usuario)
9. [Paso 6 — Efectos Visuales y Animaciones](#9-paso-6--efectos-visuales-y-animaciones)
10. [Paso 7 — Manejo de Errores](#10-paso-7--manejo-de-errores)
11. [Paso 8 — Optimización](#11-paso-8--optimización)
12. [Modelos de Datos](#12-modelos-de-datos)
13. [Usuarios de Prueba](#13-usuarios-de-prueba)
14. [Requisitos Técnicos](#14-requisitos-técnicos)
15. [Instrucciones de Instalación](#15-instrucciones-de-instalación)

---

## 1. Descripción del Proyecto

Una pizzería necesitaba digitalizar su operación diaria. Esta aplicación móvil resuelve cuatro necesidades centrales:

| Necesidad | Solución implementada |
|---|---|
| Gestión de pedidos | Registro, seguimiento de estado y eliminación de pedidos con detalle completo de pizza |
| Registro de clientes | CRUD completo con búsqueda y ordenamiento |
| Coordinación de repartidores | Asignación de pedidos y actualización de estado de entrega en tiempo real |
| Notificaciones automáticas | Avisos al cliente en cada cambio de estado y para promociones especiales |

**Métricas del proyecto:**
- 27 clases Kotlin
- 13 layouts XML
- 3 animaciones
- 2 193 líneas de código fuente
- 5 módulos funcionales independientes

---

## 2. Arquitectura del Sistema

El proyecto aplica el patrón **MVVM (Model-View-ViewModel)** con separación estricta de capas:

```
┌─────────────────────────────────────────────────────┐
│                     VIEW (UI)                        │
│  Activities + Adapters + Layouts XML                 │
│  LoginActivity · PedidosActivity · ClientesActivity  │
│  EntregasActivity · NotificacionesActivity           │
│  MisPedidosActivity · DashboardActivity              │
└──────────────────────┬──────────────────────────────┘
                       │  LiveData (observación reactiva)
┌──────────────────────▼──────────────────────────────┐
│                   VIEWMODEL                          │
│  AuthViewModel · PedidoViewModel · ClienteViewModel  │
│  NotificacionViewModel                               │
│  Expone LiveData · No tiene referencias a la UI      │
└──────────────────────┬──────────────────────────────┘
                       │  Llamadas a métodos
┌──────────────────────▼──────────────────────────────┐
│                 REPOSITORY (Datos)                   │
│  UsuarioRepository · PedidoRepository                │
│  ClienteRepository · NotificacionRepository          │
│  RepartidorRepository                                │
│  Fuente única de verdad — datos en memoria (demo)    │
└──────────────────────┬──────────────────────────────┘
                       │
┌──────────────────────▼──────────────────────────────┐
│                    MODELS                            │
│  Usuario · Cliente · Pedido · Pizza                  │
│  Repartidor · Notificacion · ResultadoOperacion<T>   │
└─────────────────────────────────────────────────────┘
```

**Por qué MVVM:**  
- El ViewModel sobrevive rotaciones de pantalla sin perder estado.  
- LiveData notifica cambios de forma reactiva sin acoplar la UI a la lógica.  
- Los repositorios son intercambiables (en producción se reemplazan por Room + Retrofit sin tocar la UI).

---

## 3. Estructura del Proyecto

```
PizzeriaApp/
├── app/
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/pizzeria/app/
│       │   ├── PizzeriaApplication.kt          ← Application: canales de notif. + error global
│       │   ├── data/
│       │   │   ├── model/
│       │   │   │   └── Models.kt               ← Todas las data classes y enums
│       │   │   └── repository/
│       │   │       ├── UsuarioRepository.kt
│       │   │       ├── ClienteRepository.kt
│       │   │       ├── PedidoRepository.kt
│       │   │       ├── NotificacionRepository.kt
│       │   │       └── RepartidorRepository.kt
│       │   ├── ui/
│       │   │   ├── auth/
│       │   │   │   ├── LoginActivity.kt
│       │   │   │   ├── RecuperarPasswordActivity.kt
│       │   │   │   └── AuthViewModel.kt
│       │   │   ├── dashboard/
│       │   │   │   └── DashboardActivity.kt
│       │   │   ├── pedidos/
│       │   │   │   ├── PedidosActivity.kt
│       │   │   │   ├── NuevoPedidoActivity.kt
│       │   │   │   ├── MisPedidosActivity.kt   ← Vista exclusiva del cliente
│       │   │   │   ├── PedidoViewModel.kt
│       │   │   │   └── PedidoAdapter.kt
│       │   │   ├── clientes/
│       │   │   │   ├── ClientesActivity.kt
│       │   │   │   ├── ClienteFormActivity.kt
│       │   │   │   ├── ClienteViewModel.kt
│       │   │   │   └── ClienteAdapter.kt
│       │   │   ├── entregas/
│       │   │   │   └── EntregasActivity.kt
│       │   │   └── notificaciones/
│       │   │       ├── NotificacionesActivity.kt
│       │   │       ├── NotificacionViewModel.kt
│       │   │       └── NotificacionAdapter.kt
│       │   └── utils/
│       │       ├── ErrorHandler.kt             ← Manejo centralizado de excepciones
│       │       ├── Validaciones.kt             ← Validaciones reutilizables
│       │       └── Extensions.kt               ← Extensiones Kotlin para la UI
│       └── res/
│           ├── layout/                         ← 13 archivos XML de pantallas e ítems
│           ├── anim/                           ← fade_in.xml · fade_out.xml · shake.xml
│           ├── drawable/                       ← Fondos y formas vectoriales
│           └── values/
│               ├── colors.xml
│               ├── strings.xml
│               └── themes.xml
├── build.gradle
├── settings.gradle
└── gradle.properties
```

---

## 4. Paso 1 — Sistema de Autenticación

**Requerimiento:** Personal autorizado debe iniciar sesión y recuperar su contraseña.

### Implementación

**`LoginActivity.kt`** — Pantalla de acceso:
```kotlin
// Validación antes de llamar al ViewModel
btnLogin.setOnClickListener {
    val email    = etEmail.text.toString()
    val password = etPassword.text.toString()
    when {
        email.isBlank()    -> etEmail.error    = "Ingresa tu email"
        password.isBlank() -> etPassword.error = "Ingresa tu contraseña"
        else               -> viewModel.iniciarSesion(email, password)
    }
}
```

**`AuthViewModel.kt`** — Lógica de autenticación:
```kotlin
fun iniciarSesion(email: String, password: String) {
    _cargando.value = true
    try {
        val resultado = repository.iniciarSesion(email.trim(), password)
        if (resultado.exito) usuarioActual = resultado.datos
        _resultadoLogin.value = resultado
    } catch (e: Exception) {
        _resultadoLogin.value = ResultadoOperacion(false, error = "Error inesperado: ${e.message}")
    } finally {
        _cargando.value = false
    }
}
```

**`UsuarioRepository.kt`** — Validación de credenciales:
```kotlin
fun iniciarSesion(email: String, password: String): ResultadoOperacion<Usuario> {
    val usuario = usuarios.find {
        it.email.equals(email.trim(), ignoreCase = true) && it.password == password
    }
    return if (usuario != null && usuario.activo)
        ResultadoOperacion(true, datos = usuario)
    else
        ResultadoOperacion(false, error = "Credenciales incorrectas o cuenta inactiva")
}
```

**`RecuperarPasswordActivity.kt`** — Recuperación de contraseña:
```kotlin
// Verifica que el email exista y simula el envío de un enlace
fun recuperarPassword(email: String): ResultadoOperacion<String> {
    val existe = usuarios.any { it.email.equals(email.trim(), ignoreCase = true) }
    return if (existe)
        ResultadoOperacion(true, datos = "Se ha enviado un enlace de recuperación a $email")
    else
        ResultadoOperacion(false, error = "No existe una cuenta con ese email")
}
```

**Control de acceso por rol** — `DashboardActivity.kt`:
```kotlin
when (usuario.rol) {
    RolUsuario.ADMIN      -> { /* ve todo */ }
    RolUsuario.REPARTIDOR -> { btnClientes.visibility = View.GONE }
    RolUsuario.CLIENTE    -> { layoutAdmin.visibility = View.GONE }
}
```

---

## 5. Paso 2 — Gestión de Entidades

**Requerimiento:** Crear, modificar, eliminar y visualizar pedidos y clientes. Filtrar y ordenar.

### Gestión de Pedidos

| Operación | Método | Archivo |
|---|---|---|
| Crear | `PedidoRepository.agregar()` | `NuevoPedidoActivity` |
| Actualizar estado | `PedidoRepository.actualizarEstado()` | `PedidosActivity` (diálogo) |
| Eliminar | `PedidoRepository.eliminar()` | `PedidosActivity` (con confirmación) |
| Filtrar | `PedidoRepository.filtrarYOrdenar()` | `PedidosActivity` (Spinner) |
| Buscar por cliente | `PedidoRepository.obtenerPorCliente()` | `MisPedidosActivity` |

**Filtrado por estado — `PedidoRepository.kt`:**
```kotlin
fun filtrarYOrdenar(
    estado: EstadoPedido? = null,
    tipoEntrega: TipoEntrega? = null,
    masRecientesPrimero: Boolean = true
): List<Pedido> {
    var resultado = pedidos.toList()
    estado?.let      { resultado = resultado.filter { p -> p.estado == it } }
    tipoEntrega?.let { resultado = resultado.filter { p -> p.tipoEntrega == it } }
    return if (masRecientesPrimero)
        resultado.sortedByDescending { it.fechaCreacion }
    else
        resultado.sortedBy { it.fechaCreacion }
}
```

**Formulario de nuevo pedido** — campos implementados en `NuevoPedidoActivity`:
- Nombre del cliente
- Tipo de pizza (Spinner: 7 opciones)
- Ingredientes (campo libre, separados por coma)
- Tamaño (Spinner: Personal / Mediana / Grande / Familiar)
- Tipo de entrega (Spinner: Domicilio / Retiro en local)
- Dirección de entrega
- Notas adicionales

### Gestión de Clientes

| Operación | Método | Archivo |
|---|---|---|
| Crear | `ClienteRepository.agregar()` | `ClienteFormActivity` |
| Editar | `ClienteRepository.actualizar()` | `ClienteFormActivity` (modo edición) |
| Eliminar | `ClienteRepository.eliminar()` | `ClientesActivity` (con confirmación) |
| Buscar | `ClienteRepository.buscar()` | `ClientesActivity` (campo texto) |
| Ordenar A→Z / Z→A | `ClienteRepository.ordenarPorNombre()` | `ClientesActivity` (botón toggle) |

**Búsqueda en múltiples campos — `ClienteRepository.kt`:**
```kotlin
fun buscar(termino: String): List<Cliente> {
    val t = termino.lowercase()
    return clientes.filter {
        it.nombre.lowercase().contains(t) ||
        it.telefono.contains(t) ||
        it.email.lowercase().contains(t) ||
        it.direccion.lowercase().contains(t)
    }
}
```

---

## 6. Paso 3 — Gestión de Eventos

**Requerimiento:** Registrar y gestionar actividades importantes con seguimiento.

### Seguimiento de pedidos

Cada `Pedido` almacena dos marcas de tiempo:

```kotlin
data class Pedido(
    val fechaCreacion: Date = Date(),       // Inmutable: cuándo se creó
    var fechaActualizacion: Date = Date(),  // Mutable: último cambio de estado
    var estado: EstadoPedido = EstadoPedido.EN_PREPARACION,
    // ...
)
```

Cuando se actualiza el estado, se registra automáticamente:
```kotlin
fun actualizarEstado(pedidoId: String, nuevoEstado: EstadoPedido): ResultadoOperacion<Pedido> {
    val pedido = pedidos.find { it.id == pedidoId } ?: return ResultadoOperacion(false, ...)
    pedido.estado = nuevoEstado
    pedido.fechaActualizacion = Date()   // ← timestamp del evento
    return ResultadoOperacion(true, datos = pedido)
}
```

### Historial del cliente — `MisPedidosActivity.kt`

Los clientes consultan todo su historial con resumen estadístico usando colecciones Kotlin:

```kotlin
val activos    = misPedidos.count { it.estado != EstadoPedido.ENTREGADO }
val entregados = misPedidos.count { it.estado == EstadoPedido.ENTREGADO }
val totalGasto = misPedidos
    .filter { it.estado == EstadoPedido.ENTREGADO }
    .sumOf { it.total }
```

### Estados del ciclo de vida de un pedido

```
EN_PREPARACION  →  EN_CAMINO  →  ENTREGADO
       ↓
   CANCELADO
```

Cada transición genera automáticamente una notificación al cliente.

---

## 7. Paso 4 — Sistema de Notificaciones

**Requerimiento:** Notificaciones automáticas sobre estado de pedidos y promociones.

### Disparador automático

Cada vez que un pedido cambia de estado, `PedidoViewModel` llama al repositorio de notificaciones sin intervención manual:

```kotlin
fun actualizarEstado(pedidoId: String, nuevoEstado: EstadoPedido) {
    val resultado = pedidoRepo.actualizarEstado(pedidoId, nuevoEstado)
    if (resultado.exito) {
        val pedido = resultado.datos!!
        // ↓ Notificación automática al cliente
        notifRepo.notificarCambioEstado(pedido.clienteId, pedidoId, nuevoEstado)
    }
}
```

### Mensajes por estado — `NotificacionRepository.kt`

```kotlin
fun notificarCambioEstado(clienteId: String, pedidoId: String, nuevoEstado: EstadoPedido) {
    val (titulo, mensaje) = when (nuevoEstado) {
        EN_PREPARACION -> "Pedido en preparación"   to "Tu pedido #$pedidoId está siendo preparado."
        EN_CAMINO      -> "¡Tu pedido viene en camino!" to "Estará pronto en tu puerta."
        ENTREGADO      -> "Pedido entregado"         to "¡Buen provecho!"
        CANCELADO      -> "Pedido cancelado"         to "Tu pedido #$pedidoId ha sido cancelado."
    }
    enviar(clienteId, titulo, mensaje, TipoNotificacion.INFO)
}
```

### Tipos de notificación

| Tipo | Uso | Indicador visual |
|---|---|---|
| `INFO` | Cambios de estado del pedido | ℹ️ |
| `PROMOCION` | Ofertas y descuentos | 🎉 |
| `ALERTA` | Situaciones que requieren atención | ⚠️ |

### Pantalla de notificaciones

- Lista ordenada de más reciente a más antigua.
- Notificaciones no leídas: fondo amarillo + título en negrita.
- Botón "Marcar como leída" por ítem.
- Botón "Marcar todas leídas" en el header.

### Canales del sistema Android — `PizzeriaApplication.kt`

```kotlin
// Requerido desde Android 8 (API 26) para mostrar notificaciones
val canalPedidos = NotificationChannel(
    "canal_pedidos",
    "Estado de pedidos",
    NotificationManager.IMPORTANCE_HIGH
)
```

---

## 8. Paso 5 — Interfaz de Usuario

**Requerimiento:** Componentes básicos, formularios intuitivos y distintos tipos de layouts.

### Pantallas implementadas

| Pantalla | Layout | Propósito |
|---|---|---|
| Login | `activity_login.xml` | Acceso al sistema |
| Recuperar contraseña | `activity_recuperar_password.xml` | Restablecimiento de acceso |
| Dashboard | `activity_dashboard.xml` | Menú principal adaptado por rol |
| Pedidos | `activity_pedidos.xml` | Lista y filtros de pedidos |
| Nuevo pedido | `activity_nuevo_pedido.xml` | Formulario de registro |
| Clientes | `activity_clientes.xml` | Lista con búsqueda y ordenamiento |
| Formulario cliente | `activity_cliente_form.xml` | Crear / editar cliente |
| Entregas | `activity_entregas.xml` | Coordinación de repartidores |
| Mis pedidos | `activity_mis_pedidos.xml` | Vista del cliente: historial |
| Notificaciones | `activity_notificaciones.xml` | Centro de mensajes |
| Ítem pedido | `item_pedido.xml` | Tarjeta en RecyclerView |
| Ítem cliente | `item_cliente.xml` | Tarjeta en RecyclerView |
| Ítem notificación | `item_notificacion.xml` | Tarjeta en RecyclerView |

### Tipos de layouts usados

| Tipo | Dónde se usa |
|---|---|
| `ScrollView` | Formularios (login, cliente, nuevo pedido) |
| `LinearLayout` | Organización vertical/horizontal general |
| `RecyclerView` | Listas de pedidos, clientes, notificaciones |
| `CardView` | Ítems de listas con elevación y bordes redondeados |
| `Spinner` | Selectores de estado, tipo de pizza, tamaño, entrega |
| `ProgressBar` | Indicador de carga durante operaciones |

### Componentes UI presentes

`Button` · `EditText` · `TextView` · `ImageView` · `Spinner` · `ProgressBar` · `CardView` · `RecyclerView` · `AlertDialog` · `Toast`

### Paleta de colores

```xml
primaryColor   → #C0392B  (rojo pizzería)
primaryDark    → #922B21
secondaryColor → #E67E22  (naranja)
accentColor    → #F39C12  (amarillo)
fondoApp       → #FAF9F6  (blanco cálido)
```

---

## 9. Paso 6 — Efectos Visuales y Animaciones

**Requerimiento:** Fade in/out y animaciones que mejoren la experiencia sin afectar el rendimiento.

### Animaciones implementadas

**`fade_in.xml`** — Entrada suave de pantallas e ítems:
```xml
<alpha
    android:fromAlpha="0.0"
    android:toAlpha="1.0"
    android:duration="400"
    android:interpolator="@android:anim/decelerate_interpolator" />
```

**`fade_out.xml`** — Salida al navegar:
```xml
<alpha
    android:fromAlpha="1.0"
    android:toAlpha="0.0"
    android:duration="300"
    android:interpolator="@android:anim/accelerate_interpolator" />
```

**`shake.xml`** — Sacudida en error de login:
```xml
<translate
    android:fromXDelta="-12dp"
    android:toXDelta="12dp"
    android:duration="80"
    android:repeatCount="5"
    android:repeatMode="reverse" />
```

### Dónde se aplican

| Animación | Se activa en |
|---|---|
| `fade_in` | Entrada de cada Activity (`onCreate`) |
| `fade_in` | Cada ítem del RecyclerView al aparecer (`onBindViewHolder`) |
| `fade_out` | Transición al salir de una pantalla (`overridePendingTransition`) |
| `shake` | Campos de email y contraseña cuando el login falla |

### Extensiones de utilidad — `Extensions.kt`

```kotlin
fun View.mostrarConFade() {
    val anim = AnimationUtils.loadAnimation(context, R.anim.fade_in)
    visibility = View.VISIBLE
    startAnimation(anim)
}

fun View.ocultarConFade() {
    val anim = AnimationUtils.loadAnimation(context, R.anim.fade_out)
    startAnimation(anim)
    visibility = View.GONE
}
```

---

## 10. Paso 7 — Manejo de Errores

**Requerimiento:** Manejo de excepciones que garantice estabilidad sin interrumpir al usuario.

### Estrategia en capas

```
UI (Activity)
  └─ Muestra Toast con mensaje amigable
        └─ ViewModel
             └─ try-catch-finally en cada operación
                  └─ Repository
                       └─ ResultadoOperacion<T> como wrapper
                            └─ ErrorHandler.kt (clasificación)
```

### `ResultadoOperacion<T>` — Wrapper tipado

```kotlin
data class ResultadoOperacion<T>(
    val exito: Boolean,
    val datos: T? = null,
    val error: String? = null
)
```

Permite que el ViewModel comunique éxito o error a la UI de forma segura sin lanzar excepciones hacia arriba.

### `ErrorHandler.kt` — Clasificación centralizada

```kotlin
fun manejar(e: Exception, contexto: String = ""): String = when (e) {
    is IllegalArgumentException  -> "Datos inválidos: ${e.message}"
    is IllegalStateException     -> "Estado incorrecto de la operación"
    is NullPointerException      -> "No se encontró el elemento solicitado"
    is IndexOutOfBoundsException -> "Error al acceder a los datos"
    is NumberFormatException     -> "El valor ingresado no es un número válido"
    else                         -> "Ha ocurrido un error inesperado. Intenta de nuevo."
}
```

### `Validaciones.kt` — Validación preventiva

```kotlin
// Uso en formularios antes de llamar al repositorio
val errores = Validaciones.validarCampos(mapOf(
    "email"    to { validarEmail(email) },
    "nombre"   to { validarNombre(nombre) },
    "telefono" to { validarTelefono(telefono) }
))
if (errores.isEmpty()) guardar()
```

### Manejador global — `PizzeriaApplication.kt`

```kotlin
Thread.setDefaultUncaughtExceptionHandler { hilo, excepcion ->
    Log.e(TAG, "Excepción no capturada en '${hilo.name}': ${excepcion.message}", excepcion)
    manejadorOriginal?.uncaughtException(hilo, excepcion)
}
```

Captura cualquier excepción no manejada, la registra en el log y delega al comportamiento original del sistema para evitar que la app cierre silenciosamente sin diagnóstico.

---

## 11. Paso 8 — Optimización

**Requerimiento:** Interacciones rápidas y fluidas con especial atención en la experiencia del usuario.

### DiffUtil en RecyclerView

Todos los adapters extienden `ListAdapter` con un `DiffUtil.ItemCallback` que solo redibuja los ítems que realmente cambiaron:

```kotlin
class PedidoDiffCallback : DiffUtil.ItemCallback<Pedido>() {
    override fun areItemsTheSame(old: Pedido, new: Pedido) = old.id == new.id
    override fun areContentsTheSame(old: Pedido, new: Pedido) =
        old.estado == new.estado && old.repartidorId == new.repartidorId
}
```

### ProgressBar y bloqueo de UI

Cada operación asíncrona muestra un indicador y deshabilita el botón para evitar doble envío:

```kotlin
viewModel.cargando.observe(this) { cargando ->
    progressBar.visibility = if (cargando) View.VISIBLE else View.GONE
    btnGuardar.isEnabled   = !cargando
}
```

### Gradle optimizado — `gradle.properties`

```properties
org.gradle.parallel=true   # compilación en paralelo
org.gradle.caching=true    # cache de tareas incrementales
```

### Visibilidad condicional por rol

El Dashboard calcula la visibilidad de cada sección una sola vez en `onCreate`, evitando re-evaluaciones en cada render.

### Separación de capas

Los repositorios están en memoria para esta demo. En producción se reemplaza solo la capa de datos (añadiendo Room o Retrofit) sin modificar ViewModels ni Activities.

---

## 12. Modelos de Datos

```kotlin
// Roles del sistema
enum class RolUsuario { ADMIN, REPARTIDOR, CLIENTE }

// Estados del ciclo de vida de un pedido
enum class EstadoPedido { EN_PREPARACION, EN_CAMINO, ENTREGADO, CANCELADO }

// Tamaños con multiplicador de precio
enum class TamanoPizza { PERSONAL(x1.0), MEDIANA(x1.5), GRANDE(x2.0), FAMILIAR(x2.5) }

data class Pedido(
    val id: String,
    val clienteId: String,
    val clienteNombre: String,
    val pizzas: List<Pizza>,          // un pedido puede tener múltiples pizzas
    val tipoEntrega: TipoEntrega,
    val direccionEntrega: String,
    var estado: EstadoPedido,
    val fechaCreacion: Date,
    var fechaActualizacion: Date,
    var repartidorId: String?,        // null hasta ser asignado
    val notas: String
) {
    val total: Double get() = pizzas.sumOf { it.precioFinal }  // calculado dinámicamente
}
```

---

## 13. Usuarios de Prueba

| Email | Contraseña | Rol | Acceso |
|---|---|---|---|
| `admin@pizzeria.cl` | `admin123` | ADMIN | Todo el sistema |
| `carlos@pizzeria.cl` | `repartidor1` | REPARTIDOR | Pedidos + Entregas |
| `maria@pizzeria.cl` | `repartidor2` | REPARTIDOR | Pedidos + Entregas |
| `juan@correo.cl` | `cliente123` | CLIENTE | Mis Pedidos + Notificaciones |
| `ana@correo.cl` | `cliente456` | CLIENTE | Mis Pedidos + Notificaciones |

---

## 14. Requisitos Técnicos

| Requisito | Valor |
|---|---|
| `minSdk` | 26 (Android 8.0) |
| `targetSdk` | 34 (Android 14) |
| `compileSdk` | 34 |
| Kotlin | 1.9.22 |
| AGP (Android Gradle Plugin) | 8.2.2 |
| Gradle | 8.4 |

### Dependencias principales

```gradle
// Arquitectura
implementation 'androidx.lifecycle:lifecycle-viewmodel-ktx:2.7.0'
implementation 'androidx.lifecycle:lifecycle-livedata-ktx:2.7.0'
implementation 'androidx.activity:activity-ktx:1.8.2'

// UI
implementation 'com.google.android.material:material:1.11.0'
implementation 'androidx.cardview:cardview:1.0.0'
implementation 'androidx.recyclerview:recyclerview:1.3.2'
```

---

## 15. Instrucciones de Instalación

### Clonar el repositorio

```bash
git clone https://github.com/<usuario>/pizzeria-app-movil.git
cd pizzeria-app-movil
```

### Abrir en Android Studio

1. Abrir **Android Studio** (Hedgehog 2023.1.1 o superior).
2. Seleccionar **File → Open** y navegar a la carpeta `PizzeriaApp/`.
3. Esperar a que Gradle sincronice las dependencias.

### Ejecutar

1. Conectar un dispositivo Android (API 26+) o crear un emulador.
2. Presionar **Run ▶** o `Shift+F10`.
3. Iniciar sesión con cualquiera de los [usuarios de prueba](#13-usuarios-de-prueba).

---

## Diagrama de navegación

```
                    ┌─────────────┐
                    │  LoginActivity  │
                    │  (Inicio)   │
                    └──────┬──────┘
                           │ login exitoso
                    ┌──────▼──────┐
                    │  Dashboard  │
                    └──┬──┬──┬───┘
           ____________│  │  │____________
          │             │  │             │
   ┌──────▼─────┐  ┌───▼──▼───┐  ┌──────▼──────┐
   │  Pedidos   │  │ Clientes │  │ Notificaciones│
   │ (Admin/Rep)│  │(Solo Admin)│  │  (Todos)    │
   └──────┬─────┘  └──────────┘  └─────────────┘
          │
   ┌──────▼─────────────────────┐
   │  NuevoPedido / Entregas    │
   │  MisPedidos (solo Cliente) │
   └────────────────────────────┘
```

---

*Proyecto desarrollado para el Examen Final de Desarrollo Móvil — DUOC UC 2024*
