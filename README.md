# ⚓ Ancla

App Android para ayudar a adultos con TDAH a organizarse en el día a día.

Ancla hace de "función ejecutiva externa": se encarga de lo que al cerebro con TDAH le cuesta, como empezar tareas, calcular el tiempo, acordarse de las cosas y pasar de una actividad a otra. La idea es entrar, hacer una cosa y salir, sin tener que montar ningún sistema y sin castigos ni culpa.

Proyecto Intermodular de FP, desarrollado por Adrián ([@AdriReyDev](https://github.com/AdriReyDev)).

## Estado

🚧 En desarrollo.

| Funcionalidad | Estado |
| --- | --- |
| Captura rápida: apuntar una idea o tarea en segundos | ✅ Hecho (en memoria) |
| Guardar las tareas en una base de datos local (Room) | ⏳ En curso |
| Tareas por pasos, mostrando solo el siguiente | 📋 Previsto |
| Recordatorios y modo espera, con alarma que se apaga escaneando un QR y aviso a pantalla completa | 📋 Previsto |
| Sesión de foco que no corta el hiperfoco (Flowmodoro) y meta del día | 📋 Previsto |
| Aprender a estimar: comparar el tiempo estimado con el real | 📋 Previsto |
| "¿Qué hago ahora?": propone una tarea según tu tiempo y energía | 📋 Previsto |

## Tecnologías

- Kotlin
- Jetpack Compose + Material 3
- Arquitectura MVVM (ViewModel)
- Room (base de datos local)
- Android Studio

## Requisitos

- Android 8.0 (API 26) o superior
- Android Studio reciente para compilar

## Cómo ejecutarla

1. Clona el repositorio:
   ```
   git clone https://github.com/AdriReyDev/Ancla.git
   ```
2. Ábrelo con Android Studio (*File > Open*) y espera a que sincronice Gradle.
3. Pulsa ▶️ *Run* con un emulador o un móvil conectado.
