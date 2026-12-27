# ⚓ Ancla

App Android para ayudar a adultos con TDAH a organizarse en el día a día.

Ancla hace de "función ejecutiva externa": se encarga de lo que al cerebro con TDAH le cuesta, como empezar tareas, calcular el tiempo, acordarse de las cosas y pasar de una actividad a otra. La idea es entrar, hacer una cosa y salir, sin tener que montar ningún sistema y sin castigos ni culpa.

Proyecto Intermodular de FP, desarrollado por Adrián ([@AdriReyDev](https://github.com/AdriReyDev)).

## Estado

🚧 En desarrollo.

| Funcionalidad | Estado |
| --- | --- |
| Captura rápida: apuntar una idea o tarea en segundos | ✅ Hecho |
| Guardar las tareas en una base de datos local (Room) | ✅ Hecho |
| Tareas por pasos (hasta 5), mostrando solo el siguiente | ✅ Hecho |
| Sugerir los pasos con IA (Gemini), para corregirlos y guardarlos | ✅ Hecho |
| Versión mínima de una tarea, para los días con poca energía: la propone Gemini al guardar y se puede corregir o borrar | ✅ Hecho |
| Recordatorios y modo espera, con alarma que se apaga escaneando un QR y aviso a pantalla completa | 📋 Previsto |
| Sesión de foco que no corta el hiperfoco (Flowmodoro) y meta del día | 📋 Previsto |
| Aprender a estimar: comparar el tiempo estimado con el real | 📋 Previsto |
| "¿Qué hago ahora?": propone una tarea según tu tiempo y energía | 📋 Previsto |

## Tecnologías

- Kotlin
- Jetpack Compose + Material 3
- Arquitectura MVVM (ViewModel)
- Room (base de datos local)
- Firebase AI Logic con Gemini (sugerencias de pasos y versión mínima)
- Firebase App Check (protege el acceso a Gemini)
- Android Studio

## Requisitos

- Android 8.0 (API 26) o superior
- Android Studio reciente para compilar
- Un proyecto propio de Firebase (sirve el plan gratuito)
- Conexión a internet solo para lo que usa Gemini (sugerir pasos y proponer la versión mínima); el resto funciona sin ella

## Cómo ejecutarla

1. Clona el repositorio:
   ```
   git clone https://github.com/AdriReyDev/Ancla.git
   ```
2. Ábrelo con Android Studio (*File > Open*) y espera a que sincronice Gradle.
3. Crea un proyecto en [Firebase](https://console.firebase.google.com/), añade una app Android con el paquete `com.adrireydev.ancla` y activa **AI Logic** con la Gemini Developer API.
4. Descarga el archivo `google-services.json` y cópialo en la carpeta `app`. No está en el repositorio porque contiene la configuración privada de cada proyecto, y sin él la app no compila.
5. Pulsa ▶️ *Run* con un emulador o un móvil conectado.
6. Para que funcione Gemini, busca en Logcat el *debug token* de App Check y regístralo en Firebase (*App Check > Apps > Administrar tokens de depuración*). Ese token es privado: no lo publiques.

## Privacidad

Las tareas y los pasos se guardan en una base de datos del dispositivo. El texto de cada tarea se envía a Gemini (Google) al guardarla, para proponer su versión mínima, y al pedir sugerencias de pasos, así que conviene no escribir datos personales en ella.
