# Remover Apps 🚀

[![Kotlin Version](https://img.shields.io/badge/Kotlin-2.0.21-blue.svg?style=flat&logo=kotlin)](https://kotlinlang.org/)
[![Android SDK](https://img.shields.io/badge/Android-SDK%2029%2B-green.svg?style=flat&logo=android)](https://developer.android.com/about/versions/android-10)
[![Status](https://img.shields.io/badge/Status-In%20Development-orange.svg)]()
[![License](https://img.shields.io/badge/License-MIT-purple.svg)](LICENSE)


**Remover Apps** es una herramienta potente y minimalista diseñada para facilitar la gestión y desinstalación de aplicaciones en dispositivos Android. Con una interfaz moderna basada en Material 3, permite a los usuarios mantener su dispositivo limpio de forma rápida y eficiente.


---

## 📱 Descripción


Esta aplicación permite listar todas las aplicaciones instaladas en el dispositivo, ofreciendo capacidades de búsqueda instantánea, filtrado avanzado (apps de usuario vs sistema) y múltiples opciones de ordenamiento. Es ideal para usuarios que buscan un control total sobre el software instalado en su terminal.


### Características principales:
- ✅ **Búsqueda instantánea**: Encuentra cualquier app por nombre o paquete.
- ✅ **Filtros avanzados**: Visualiza solo apps de usuario, de sistema o todas las apps.
- ✅ **Ordenamiento flexible**: Ordena por nombre, tamaño de la APK o fecha de instalación.
- ✅ **Desinstalación masiva**: Selecciona múltiples aplicaciones para eliminarlas de una sola vez.
- ⚡ **Soporte Root Opcional**: El acceso Root **solo es necesario** para desinstalar aplicaciones del sistema mediante comandos SU. Para apps de usuario, funciona de forma estándar.
- ✅ **Pull-to-Refresh**: Actualiza la lista de apps instaladas deslizando hacia abajo.
- ✅ **Auto-refresh**: La lista se actualiza automáticamente al regresar a la app después de una desinstalación.
- ✅ **Confirmación personalizable**: Opción para mostrar u omitir el diálogo de confirmación antes de desinstalar.


---

## 🛠️ Tecnologías Usadas


El proyecto está construido siguiendo las mejores prácticas de desarrollo moderno en Android:


- **Kotlin**: Lenguaje de programación principal (v2.0.21).
- **Jetpack Compose**: Framework declarativo para la interfaz de usuario.
- **Material 3**: Sistema de diseño moderno y dinámico.
- **Coroutines & Flow**: Manejo eficiente de operaciones asíncronas y flujos de datos.
- **Hilt**: Inyección de dependencias con soporte para KSP.
- **Lifecycle (ViewModel & StateFlow)**: Gestión del estado de la UI y ciclo de vida.


---

## 🏗️ Arquitectura


La aplicación sigue el patrón de arquitectura **MVVM (Model-View-ViewModel)** combinado con los principios de **Clean Architecture**:


- **Model**: Capa de datos y lógica de negocio (`AppItem`, `AppsFilter`, `SortOption`).
- **View**: UI reactiva construida con Composables.
- **ViewModel**: Puente entre la lógica y la UI, exponiendo el estado mediante `StateFlow`.
- **Repository**: Abstracción de la fuente de datos (PackageManager).


### Estructura del proyecto:
app/src/main/java/com/jhosue/removerapps/
├── model/
│   └── AppItem.kt           # Modelos de datos
├── repository/
│   └── AppRepository.kt     # Capa de datos (PackageManager)
├── viewmodel/
│   └── AppViewModel.kt      # Lógica de negocio y estado
├── ui/theme/                # Tema de la app
├── MainActivity.kt          # Pantalla principal
└── RemoverAppsApplication.kt # Aplicación Hilt




---

## 📋 Requisitos


- **Versión mínima de Android**: API 29 (Android 10.0)
- **Target SDK**: API 36 (Android 16 experimental)
- **Permisos principales**:
    - `QUERY_ALL_PACKAGES`: Para listar las aplicaciones instaladas.
    - `REQUEST_DELETE_PACKAGES`: Para solicitar la desinstalación al sistema.


---

## 🚀 Cómo clonar y correr el proyecto


Para ejecutar el proyecto localmente, asegúrate de tener instalado **Android Studio Ladybug (o superior)**.


1. **Clonar el repositorio**:
   ```bash
   git clone https://github.com/jhosuehag/Remover-Apps.git
   ```

2. **Abrir en Android Studio**:
   Pulsa en File > Open y selecciona la carpeta del proyecto.


3. **Sincronizar Gradle**:
   Deja que Android Studio descargue las dependencias necesarias.


4. **Ejecutar**:
   Conecta un dispositivo físico o inicia un emulador (API 29+) y pulsa Run.


---

## 📊 Estado del proyecto

El proyecto se encuentra actualmente en desarrollo activo. Las funcionalidades de listado, filtrado, búsqueda, ordenamiento y desinstalación están operativas con una arquitectura robusta basada en MVVM y Clean Architecture.


---

## 📄 Changelog

### v1.1.0 (2025)

- Migración a MVVM completo: Implementación de arquitectura Clean Architecture con ViewModel, Repository y Model separados.


- Hilt integrado: Sistema de inyección de dependencias configurado con KSP.


- Pull-to-Refresh: Implementado con PullToRefreshBox de Material 3 para actualizar la lista de apps.


- Filtros mejorados: Lógica de filtrado corregida para mostrar User Apps, System Apps o All Apps de forma exclusiva.


- Auto-refresh: La lista se actualiza automáticamente al volver a la app desde ON_RESUME usando LifecycleEventObserver.


- Opción de confirmación: Persistencia del estado de advertencia antes de desinstalar.


### v1.0.0 (2025)

- Versión inicial con funcionalidades básicas de listado y desinstalación.


---

## 📄 Licencia

Este proyecto está bajo la Licencia MIT. Consulta el archivo LICENSE para más detalles.


Desarrollado con ❤️ por Jhosue Acosta Garcia.
