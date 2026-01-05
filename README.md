# Location Tracker - Aplicación de Rastreo de Ubicación en Tiempo Real

## Descripción

Aplicación Android nativa para rastrear y mostrar la ubicación del usuario en tiempo real, con actualizaciones en el mapa incluso cuando la aplicación está en segundo plano.

**Desarrollada para:** Desarrollo de Aplicaciones Móviles Nativas  
**Institución:** IPN - ESCOM  
**Compatibilidad:** Android 7.0 (API 24) o superior

## Características Principales

### 1. Rastreo de Ubicación
- ✅ Obtención de coordenadas GPS (latitud, longitud)
- ✅ Intervalos de actualización configurables:
  - 10 segundos (alto consumo de batería)
  - 60 segundos (balanceado)
  - 5 minutos (bajo consumo)
- ✅ Funcionamiento en segundo plano mediante Foreground Service
- ✅ Notificación persistente configurable (ON/OFF)

### 2. Visualización en Mapa
- ✅ Integración con OpenStreetMap (OSMDroid) - **GRATUITO, SIN API KEY**
- ✅ Marcador de posición actual del usuario
- ✅ Dibujo de ruta conectando posiciones registradas
- ✅ Actualización en tiempo real cuando la app está en primer plano

### 3. Almacenamiento de Historial
- ✅ Base de datos local con Room (SQLite)
- ✅ Cada registro incluye:
  - Latitud
  - Longitud
  - Timestamp
  - Precisión
  - Altitud (opcional)
  - Velocidad (opcional)

### 4. Interfaz de Usuario
- ✅ Pantalla principal con:
  - Mapa mostrando ubicación actual y ruta
  - Coordenadas GPS actuales
  - Selector de intervalo de actualización
  - Botones iniciar/detener rastreo
  - Botón para ver historial completo
- ✅ Pantalla de historial con lista de ubicaciones
- ✅ Temas personalizables:
  - Tema Guinda (IPN)
  - Tema Azul (ESCOM)
- ✅ Soporte para modo claro/oscuro del sistema

### 5. Funcionalidades Adicionales
- ✅ Visualización de precisión de ubicación
- ✅ Opción para limpiar historial
- ✅ Indicador visual de estado del rastreo
- ✅ Manejo de permisos en tiempo de ejecución
- ✅ Optimización de batería según intervalo

## Estructura del Proyecto

```
app/src/main/java/com/ipn/escom/locationtracker/
├── LocationTrackerApp.kt          # Application class
├── data/
│   ├── entity/
│   │   └── LocationRecord.kt      # Entidad de ubicación
│   ├── dao/
│   │   └── LocationDao.kt         # Data Access Object
│   ├── database/
│   │   └── LocationDatabase.kt    # Base de datos Room
│   └── repository/
│       └── LocationRepository.kt  # Repositorio
├── service/
│   └── LocationTrackingService.kt # Servicio Foreground
├── ui/
│   ├── MainActivity.kt            # Pantalla principal
│   ├── HistoryActivity.kt         # Pantalla de historial
│   ├── SettingsActivity.kt        # Pantalla de configuración
│   ├── adapter/
│   │   └── LocationHistoryAdapter.kt
│   └── viewmodel/
│       ├── MainViewModel.kt
│       └── HistoryViewModel.kt
└── util/
    ├── PreferencesManager.kt      # Gestión de preferencias
    └── PermissionUtils.kt         # Utilidades de permisos
```

## Configuración Requerida

### ¡Sin API Key necesaria!

Esta aplicación usa **OpenStreetMap** a través de la librería **OSMDroid**, que es completamente **GRATUITA** y no requiere ninguna API key ni registro.

Los mapas se descargan directamente de los servidores de OpenStreetMap.

### Permisos Requeridos

La aplicación solicita los siguientes permisos:
- `ACCESS_FINE_LOCATION` - Ubicación precisa
- `ACCESS_COARSE_LOCATION` - Ubicación aproximada
- `ACCESS_BACKGROUND_LOCATION` - Ubicación en segundo plano (Android 10+)
- `FOREGROUND_SERVICE` - Servicio en primer plano
- `FOREGROUND_SERVICE_LOCATION` - Tipo de servicio de ubicación
- `POST_NOTIFICATIONS` - Notificaciones (Android 13+)

## Compilación

### Requisitos
- Android Studio Hedgehog (2023.1.1) o superior
- JDK 17
- Gradle 8.2
- Android SDK 34

### Pasos
1. Abre el proyecto en Android Studio
2. Sincroniza Gradle
3. Ejecuta en un dispositivo o emulador con conexión a internet

## Arquitectura

La aplicación sigue el patrón **MVVM** (Model-View-ViewModel):

- **Model**: Entidades Room, DAO, Repository
- **View**: Activities con ViewBinding
- **ViewModel**: Maneja la lógica de UI y LiveData

### Tecnologías Utilizadas
- **Kotlin** - Lenguaje de programación
- **Room** - Base de datos local
- **LiveData** - Observables reactivos
- **Coroutines** - Operaciones asíncronas
- **OSMDroid** - OpenStreetMap para Android (GRATUITO)
- **Fused Location Provider** - Obtención de ubicación
- **Material Design 3** - Componentes de UI

## Optimización de Batería

La aplicación implementa las siguientes estrategias:

1. **Intervalos configurables**: Permite al usuario elegir la frecuencia de actualización
2. **Servicio Foreground**: Mantiene el rastreo activo de manera eficiente
3. **Prioridad de ubicación**: Usa `PRIORITY_HIGH_ACCURACY` con límites de actualización

## Manejo de Errores

- **GPS desactivado**: Mensaje al usuario para activar ubicación
- **Permisos denegados**: Diálogo explicativo con opción de ir a configuración
- **Pérdida de señal GPS**: Indicador visual del estado

## Capturas de Pantalla

### Tema Guinda (IPN)
- Colores principales: #6D1A36 (Guinda), #B8860B (Dorado)

### Tema Azul (ESCOM)
- Colores principales: #003366 (Azul marino), #00A0DC (Azul claro)

## Licencia

Proyecto académico - IPN ESCOM 2026

## Autor

Desarrollado para el curso de Desarrollo de Aplicaciones Móviles Nativas
Programa: Ingeniería en Sistemas Computacionales / Plan 2020
