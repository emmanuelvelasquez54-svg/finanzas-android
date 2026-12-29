# Finanzas
Tu dinero, bajo control. Android, Kotlin, Compose, COP.

## Estado (Etapa 1: parcial)
Hecho: temas, navegación, dashboard vacío, ocultar saldos, selector de tema, CI.
Pendiente: datos (Etapa 2), gráficos, firma Release, capturas, licencia.

## Arquitectura
`ui/` pantallas, `domain/` reglas. MVVM y Room entran en la Etapa 2.

## Compilar
JDK 17 y Gradle 8.9: `gradle :app:assembleDebug`. Requiere Android 8 o superior.
