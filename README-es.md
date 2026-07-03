# AlzGame

Juegos de entrenamiento de memoria para personas con principio de Alzheimer para reforzar la memoria a corto y largo plazo.

## Características

- **3 tipos de juego**: Colores, Letras y Palabras
- **3 niveles de dificultad**: tiempos de espera crecientes (5s, 10s, 15s)
- **Memoria a corto plazo**: recuerda el estímulo después de una cuenta atrás
- **Memoria a largo plazo**: recordatorios diarios programados vía notificaciones
- **Alertas sonoras**: pitidos para atención, advertencias de cuenta atrás y feedback de respuestas
- **Reportes de progreso**: estadísticas diarias, semanales y mensuales
- **Recomendaciones automáticas**: consejos personalizados según el rendimiento
- **Bilingüe**: español e inglés (detección automática del idioma del dispositivo)

## Pantallas

| Pantalla | Descripción |
|----------|-------------|
| **Inicio** | Menú principal con 4 opciones de juego |
| **Selección de Juego** | Elegir tipo (Color/Letra/Palabra) y nivel de dificultad |
| **Juego** | Mostrar estímulo → esperar (cuenta atrás) → recordar → resultado |
| **Reportes** | Gráficas de rendimiento diario, semanal y mensual |
| **Recomendaciones** | Sugerencias personalizadas para mejorar la memoria |

## Tecnologías

- **Lenguaje**: Kotlin
- **UI**: Jetpack Compose + Material3
- **Navegación**: Navigation Compose
- **Tareas en segundo plano**: WorkManager
- **Almacenamiento**: SharedPreferences (JSON vía Gson)
- **Audio**: ToneGenerator de Android
- **Min SDK**: 24
- **Target SDK**: 36

## Arquitectura

```
com.manalejandro.alzgame/
├── data/          # Repositorio + modelos de datos
├── ui/
│   ├── theme/     # Tema adaptado para adultos mayores (letra grande, alto contraste)
│   ├── navigation/
│   ├── components/# Componentes reutilizables (temporizador, botones, visualización)
│   └── screens/   # 5 pantallas (Inicio, Selección, Juego, Reportes, Recomendaciones)
├── viewmodel/     # GameViewModel, ReportViewModel
├── worker/        # GameReminderWorker (notificaciones diarias)
└── util/          # SoundManager, Constants
```

## Compilación

```bash
./gradlew assembleDebug
```

El APK se genera en `app/build/outputs/apk/debug/app-debug.apk`.

## Licencia

[MIT](LICENSE)
