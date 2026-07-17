# Adivina el Número

Aplicación Android (Kotlin) donde el usuario intenta adivinar un número secreto generado aleatoriamente entre 1 y 100.

## Funcionalidades

- Ingreso del nombre del jugador antes de comenzar la partida.
- Generación aleatoria de un número secreto entre 1 y 100.
- 3 intentos por partida, con pistas de "mayor" o "menor" tras cada intento fallido.
- Cronómetro que mide el tiempo transcurrido durante la partida.
- Pantalla de resultado indicando si el jugador ganó o perdió, junto con el número correcto y el tiempo.
- Ranking de partidas jugadas (nombre, resultado y tiempo).

## Tecnologías

- Kotlin
- Android SDK (AppCompatActivity)
- Vistas XML tradicionales (LinearLayout, TextView, EditText, Button)

## Estructura del proyecto

```
app/src/main/java/com/taller/adivinanumero/MainActivity.kt
```

## Cómo ejecutar

1. Abrir el proyecto en Android Studio.
2. Sincronizar Gradle.
3. Ejecutar la aplicación en un emulador o dispositivo físico.
