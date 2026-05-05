# DebtOS Family (Android nativo Kotlin + Jetpack Compose)

Este modulo es una app Android de verdad lista para **abrir como proyecto Gradle** desde Android Studio (no WebView obligatorio).

## Requisitos

- Android Studio (Giraffe+ recomendado) con SDK Android.
- JDK 17 (usualmente viene con Android Studio).

## Como abrir

1. Android Studio → **File → Open...**
2. Selecciona la carpeta: `Desktop/PY/apps/android`

Android Studio deberia generar/descargar el **Gradle Wrapper** automaticamente (`gradlew.bat`) en el primer sincronizado.

Si te pide el SDK Path, revisa Android Studio SDK Manager:

- Tools → SDK Manager → **Android SDK Location**

## Backend (API Nest)

La APK habla contra `BuildConfig.API_BASE_URL`:

- Por defecto en este repo: **`http://10.0.2.2:4000`**
  - `10.0.2.2` es el shortcut del **Android Emulator** hacia el `localhost` de tu PC.
- Para **telefono real por WiFi** usa la IPv4 LAN de tu PC, por ejemplo:
  - `"http://192.168.x.x:4000"`

Para cambiar URL:

- Edit `app/build.gradle.kts` dentro de `buildConfigField("String", "API_BASE_URL", ...)` (debug),
- O duplica configuracion `release` con HTTPS cuando tengas despliegue.

## Produccion HTTPS

En `release` evita texto plano (`usesCleartextTraffic=false`). Usa `https://` en `API_BASE_URL`.

## Ejecutar

1. Arriba pon un emulador o un dispositivo con Depuracion USB.
2. **Run**.

## APK

Para generar APK debug:

Android Studio → **Build → Build Bundle(s) / APK(s) → Build APK(s)**

Output tipico:

- `apps/android/app/build/outputs/apk/debug/app-debug.apk`
