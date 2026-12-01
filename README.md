# Lumi 🌱

Aplicación Android de seguimiento del bienestar psicológico desarrollada como
proyecto final de **Programación por Componentes** (Universidad Distrital
Francisco José de Caldas, 2026-3).

Lumi acompaña al usuario en su día a día con una IA conversacional,
check-ins de ánimo, diario personal, ejercicios de respiración, un reporte
semanal descargable en PDF y un módulo de acompañamiento psicológico con
historial consultable y autorización de acceso.

---

## 📋 Características

- **Chat con IA (Lumi)** — conversación empática usando el SDK oficial de
  Google GenAI (Gemini).
- **Check-in diario de ánimo** — racha, pausa activa, vínculos y análisis
  de patrones.
- **Diario personal** y **ejercicios de respiración**.
- **Reporte de bienestar** descargable como **PDF** (guardado en `Descargas`).
- **Módulo de acompañamiento psicológico (Módulo 06)**:
  1. Iniciar conversación con la IA.
  2. Solicitar acompañamiento psicológico.
  3. Autorizar acceso al historial.
  4. Finalizar conversación.
  5. Consultar historial de acompañamiento (con búsqueda y exportación
     a PDF).
- **Notificaciones internas** para solicitudes, autorización, racha y
  exportación.
- **Soporte bilingüe** (español e inglés) según el idioma del dispositivo.
- **Autenticación** con Firebase Auth (registro, login, recuperación de
  contraseña, eliminación de cuenta).

---

## 🏗️ Arquitectura

El proyecto sigue el patrón **MVVM** (Modelo-Vista-ViewModel) con
`androidx.lifecycle.ViewModel` + Jetpack Compose:

```
app/src/main/java/com/udistrital/lumi/
├── model/              # Modelos, repositorios y utilidades de dominio
│   ├── components/     # Componentes reutilizables de UI
│   ├── navigation/     # NavGraph y rutas
│   ├── notificaciones/ # Canal y notificaciones del sistema
│   └── theme/          # Colores, tipografía y tema Material 3
├── view/               # Pantallas Composable
├── viewmodel/          # ViewModels con el estado y la lógica
└── MainActivity.kt
```

---

## 🛠️ Stack técnico

- **Lenguaje:** Kotlin
- **UI:** Jetpack Compose + Material 3
- **Arquitectura:** MVVM
- **Navegación:** Navigation Compose
- **Autenticación:** Firebase Auth
- **IA:** Google GenAI SDK (Gemini)
- **Persistencia local:** SharedPreferences por usuario
- **PDF:** `android.graphics.pdf.PdfDocument` + MediaStore
- **i18n:** `values/strings.xml` (es) + `values-en/strings.xml`
- **SDK mínimo:** 24 · **Target:** 37

---

## 🚀 Cómo compilar

**Requisitos:** Android Studio Ladybug o superior, JDK 11, un dispositivo o
emulador con Android 7.0 (API 24) o superior.

```bash
git clone https://github.com/<usuario>/Lumi.git
cd Lumi
./gradlew assembleDebug        # genera app/build/outputs/apk/debug/app-debug.apk
./gradlew installDebug         # instala directamente en el dispositivo conectado
```

> ⚠️ El archivo `google-services.json` ya está incluido en `app/`. Si lo
> regeneras, debe mantener el `applicationId` `com.udistrital.lumi`.

---

## 📦 APK

El APK compilado se publica en la sección **Releases** del repositorio
(también se puede encontrar en `app/build/outputs/apk/debug/` después de
compilar).

---

## 🌐 Cambiar el idioma

Por defecto, Lumi usa el idioma del teléfono. En Android 13+ también puede
cambiarse desde:

`Ajustes → Apps → Lumi → Idioma`

Idiomas soportados: **Español** 🇪🇸 · **English** 🇺🇸

---

## 👥 Equipo

Proyecto desarrollado por estudiantes de la Universidad Distrital
Francisco José de Caldas, en el marco de la asignatura **Programación
por Componentes** (2026-3).

---

## 📄 Licencia

Proyecto académico — uso educativo.
