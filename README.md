# Acopiados — Aplicación Android

![Kotlin](https://img.shields.io/badge/Kotlin_2.2-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack_Compose-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)
![Android](https://img.shields.io/badge/Android_7%2B-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![Hilt](https://img.shields.io/badge/Hilt-FF6F00?style=for-the-badge&logo=google&logoColor=white)
![Room](https://img.shields.io/badge/Room-4285F4?style=for-the-badge&logo=android&logoColor=white)
![Retrofit](https://img.shields.io/badge/Retrofit_3-48B983?style=for-the-badge&logo=square&logoColor=white)

**Acopiados** es la aplicación Android de la plataforma de coordinación de ayuda humanitaria. Permite a ciudadanos encontrar centros de acopio cercanos, donar recursos, solicitar ayuda, suscribirse a centros y recibir notificaciones en tiempo real ante nuevas publicaciones y campañas.

Se conecta al backend en Laravel mediante una API REST autenticada con tokens Sanctum.

---

## Funcionalidades

### Autenticación
- Registro e inicio de sesión con email y contraseña
- Almacenamiento seguro del token de sesión con DataStore
- Recuperación de contraseña con verificación por correo
- Cierre de sesión con revocación del token en el servidor

### Mapa y Búsqueda de Centros
- Mapa interactivo (OpenStreetMap) con marcadores de centros de acopio
- Ubicación del usuario en tiempo real (GPS)
- Búsqueda y filtro de centros por nombre y ubicación
- Centros cercanos ordenados por distancia

### Vista de Centro
- Detalle completo del centro: nombre, dirección, horario, descripción
- Inventario de recursos disponibles con cantidades
- Métricas del centro (donaciones, solicitudes, publicaciones)
- Botón de suscripción / cancelar suscripción
- Acceso directo a donar o solicitar recursos

### Donaciones y Solicitudes
- Flujo guiado paso a paso para registrar una donación de bienes
- Flujo guiado para registrar una solicitud de recursos
- Selección de tipo y cantidad de recurso
- Historial de transacciones del usuario

### Publicaciones y Feed
- Feed de publicaciones de los centros suscritos
- Revisar el avance de campañas y colectas activas
- Comentar y reaccionar a publicaciones

### Notificaciones
- Bandeja de notificaciones en la pantalla de inicio (campanita)
- Notificaciones automáticas al recibir nuevas publicaciones de centros suscritos
- Marca de leído por notificación

### Perfil
- Ver y editar datos personales
- Visualización del rol del usuario
- Cierre de sesión

---

## Stack Tecnológico

| Capa | Tecnología | Versión |
|---|---|---|
| Lenguaje | Kotlin | 2.2.10 |
| UI | Jetpack Compose + Material 3 | BOM 2026.02.01 |
| Arquitectura | MVVM + Clean Architecture | — |
| Inyección de dependencias | Dagger Hilt | 2.59.2 |
| Red | Retrofit + OkHttp | 3.0.0 / 5.3.2 |
| Serialización JSON | Gson | 2.10.1 |
| Caché local | Room | 2.8.4 |
| Preferencias | DataStore | 1.1.1 |
| Mapas | OSMDroid | 6.1.20 |
| Carga de imágenes | Coil | 2.7.0 |
| Navegación | Navigation Compose | 2.9.7 |
| Build | Gradle (KTS) | 9.2.1 |
| SDK mínimo | Android 7.0 | API 24 |
| SDK objetivo | Android 15 | API 35 |
| SDK compilación | — | API 36 |

---

## Arquitectura

La aplicación implementa **Clean Architecture** en tres capas con el patrón **MVVM**:

```
UI Layer         →  Composables + ViewModels (StateFlow)
Domain Layer     →  Interfaces de repositorios + Modelos de dominio
Data Layer       →  Implementaciones de repositorios (API + Room)
```

El flujo de datos es unidireccional:

```
API REST  →  RepositoryImpl  →  ViewModel (StateFlow)  →  Composable
               ↕
            Room DB (caché local)
```

**Hilt** inyecta todas las dependencias en tiempo de compilación, desde los servicios Retrofit hasta los repositorios y ViewModels.

---

## Estructura del Proyecto

```
acopiados-android/
└── app/src/main/java/com/example/acopiados/
    ├── AcopiadosApp.kt                         # Application (punto de entrada Hilt)
    ├── MainActivity.kt                         # Actividad principal
    │
    ├── data/
    │   ├── local/
    │   │   ├── AcopiadosDatabase.kt            # Base de datos Room
    │   │   ├── CentroAcopioDao.kt              # DAO para caché de centros
    │   │   ├── CentroAcopioEntity.kt           # Entidad Room
    │   │   └── SessionManager.kt              # Gestión de token con DataStore
    │   ├── mappers/
    │   │   └── Mappers.kt                      # Conversión DTO ↔ Dominio ↔ Entity
    │   ├── network/
    │   │   ├── AuthApiService.kt               # Endpoints de autenticación
    │   │   ├── CentroAcopioApiService.kt       # Endpoints de centros
    │   │   ├── RecursoApiService.kt            # Endpoints de recursos
    │   │   ├── PublicacionApiService.kt        # Endpoints de publicaciones
    │   │   ├── SubscriptionApiService.kt       # Endpoints de suscripciones
    │   │   ├── AuthInterceptor.kt              # Interceptor: agrega Bearer token
    │   │   └── dto/                            # Data Transfer Objects (respuestas API)
    │   └── repository/
    │       ├── AuthRepositoryImpl.kt
    │       ├── CentroAcopioRepositoryImpl.kt
    │       ├── RecursoRepositoryImpl.kt
    │       ├── PublicacionRepositoryImpl.kt
    │       └── SubscriptionRepositoryImpl.kt
    │
    ├── di/
    │   ├── NetworkModule.kt                    # Provee Retrofit, OkHttp, ApiServices
    │   ├── DatabaseModule.kt                   # Provee Room database y DAOs
    │   └── RepositoryModule.kt                 # Enlaza interfaces con implementaciones
    │
    ├── domain/
    │   ├── model/                              # Modelos de dominio puros
    │   │   ├── User.kt
    │   │   ├── CentroAcopio.kt
    │   │   ├── Recurso.kt
    │   │   ├── CentroMetricas.kt
    │   │   └── ...
    │   └── repository/                         # Interfaces de repositorios
    │       ├── AuthRepository.kt
    │       ├── CentroAcopioRepository.kt
    │       ├── RecursoRepository.kt
    │       ├── PublicacionRepository.kt
    │       └── SubscriptionRepository.kt
    │
    └── ui/
        ├── NavGraph.kt                         # Grafo de navegación principal
        ├── AppTopBar.kt                        # Barra superior con campanita
        ├── LoginScreen.kt
        ├── RegisterScreen.kt
        ├── HomeScreen.kt                       # Inicio con notificaciones y resumen
        ├── MapScreen.kt                        # Mapa interactivo OSMDroid
        ├── FeedScreen.kt                       # Feed de publicaciones
        ├── VistaCentroScreen.kt                # Detalle de centro + suscripción
        ├── DonateScreen.kt                     # Flujo de donación
        ├── SolicitarRecursosScreen.kt          # Flujo de solicitud de recursos
        ├── SearchCentrosScreen.kt              # Búsqueda y filtro de centros
        ├── SearchRecursosScreen.kt             # Búsqueda y filtro de recursos
        ├── ProfileScreen.kt                    # Perfil y configuración
        ├── ForgotPasswordScreen.kt             # Recuperación de contraseña
        ├── ConfigScreen.kt                     # Configuración de cuenta
        ├── auth/
        │   └── AuthViewModel.kt
        ├── centros/
        │   ├── CentroAcopioViewModel.kt
        │   └── SubscriptionViewModel.kt
        ├── notifications/
        │   └── NotificationsScreen.kt
        └── theme/                              # Colores, tipografía, tema Material 3
```

---

## Requisitos Previos

- **Android Studio** Meerkat o superior
- **JDK 17+**
- Android SDK con API 36 (compilación) y API 24+ (ejecución)
- El **backend Laravel** ejecutándose y accesible desde el dispositivo/emulador

---

## Instalación y Configuración

### 1. Clonar el repositorio

```bash
git clone https://github.com/vicente-ai/acopiados-android.git
cd acopiados-android
```

### 2. Abrir en Android Studio

`File → Open` → selecciona la carpeta del proyecto. Android Studio descargará las dependencias de Gradle automáticamente.

### 3. Configurar la URL del backend

Edita [app/src/main/java/com/example/acopiados/di/NetworkModule.kt](app/src/main/java/com/example/acopiados/di/NetworkModule.kt):

```kotlin
// Para emulador Android (localhost del PC)
private const val BASE_URL = "http://10.0.2.2:8000/api/"

// Para dispositivo físico (reemplaza con tu IP local)
// private const val BASE_URL = "http://192.168.X.X:8000/api/"
```

### 4. Compilar y ejecutar

Desde Android Studio: `Run → Run 'app'`

O desde terminal:

```bash
# Compilar APK debug
./gradlew assembleDebug

# Instalar en emulador/dispositivo conectado
./gradlew installDebug
```

---

## Ejecución

### Emulador

1. En Android Studio, abre **Device Manager**
2. Crea o selecciona un AVD con API 24 o superior
3. Inicia el emulador y ejecuta `Run → Run 'app'`
4. Asegúrate de que el backend esté corriendo con `php artisan serve`

### Dispositivo físico

1. Activa **Opciones de desarrollador** (toca 7 veces "Número de compilación" en Ajustes)
2. Habilita **Depuración USB**
3. Conecta el dispositivo por USB
4. Cambia `BASE_URL` a la IP local de tu PC
5. Ejecuta `Run → Run 'app'`

### APK de distribución

```bash
# APK debug (para pruebas)
./gradlew assembleDebug
# Salida: app/build/outputs/apk/debug/app-debug.apk

# APK release (requiere keystore configurado)
./gradlew assembleRelease
```

---

## Credenciales de Prueba

Los mismos usuarios del backend funcionan en la app:

| Rol | Email | Contraseña |
|---|---|---|
| Administrador del sistema | `admin@acopiados.cl` | `password` |
| Donante | `donante1@example.com` | `password` |
| Voluntario | `voluntario1@example.com` | `password` |

> Revisa el seeder del backend (`UsuarioSeeder.php`) para ver todos los usuarios disponibles.

---

## Dependencias Principales

| Librería | Versión | Propósito |
|---|---|---|
| Jetpack Compose BOM | 2026.02.01 | UI declarativa |
| Dagger Hilt | 2.59.2 | Inyección de dependencias |
| Retrofit | 3.0.0 | Cliente HTTP para la API REST |
| OkHttp | 5.3.2 | HTTP con interceptor de autenticación |
| Room | 2.8.4 | Caché local (centros de acopio) |
| DataStore Preferences | 1.1.1 | Persistencia del token de sesión |
| OSMDroid | 6.1.20 | Mapa interactivo OpenStreetMap |
| Navigation Compose | 2.9.7 | Navegación entre pantallas |
| Coil Compose | 2.7.0 | Carga de imágenes |
| Gson | 2.10.1 | Serialización JSON |

---

## Contribución

1. Crea una rama desde `dev`: `git checkout -b feature/nombre-funcionalidad`
2. Sigue las convenciones de código Kotlin y las guías de Jetpack Compose
3. Mantén la separación de capas: no llames la API directamente desde un Composable
4. Asegúrate de que el proyecto compile sin errores antes de abrir un PR
5. Abre un Pull Request hacia `dev` con descripción clara del cambio

---

## Equipo

Proyecto académico desarrollado en **UCSC** (Universidad Católica de la Santísima Concepción):

| Integrante | Funcionalidades |
|---|---|
| **Benjamín Bizama** | Autenticación de usuarios (centro y normales), Creación de campañas, Notificaciones por correo y Push |
| **Sebastián León** | Registrar y validar donaciones, Registrar y validar solicitudes de recursos, Configuración de mantenedores, Conexión con base de datos, Búsqueda y filtro de recursos |
| **Rodrigo Ramírez** | Crear/Editar/Eliminar publicaciones, Creación de métricas, Comentar y reaccionar a publicaciones |
| **Vicente Alarcón** | Suscripción a centros, Diseño UI, Revisión de publicaciones y campañas, Mapa de centros cercanos, Búsqueda y filtro de centros, Visualización de recursos y horarios de centros |

---
