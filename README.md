# System Dashboard

Monitor de sistema en JavaFX con estilo dark premium + glassmorphism + fondo de partículas animadas.

## Requisitos
- JDK 17 o superior
- Maven 3.8+

## Cómo correrlo
```bash
mvn clean javafx:run
```

## Cómo generar el .jar ejecutable
```bash
mvn clean package
java -jar target/system-dashboard-1.0.0.jar
```

## Cómo empaquetar como .exe nativo (Windows)
Una vez que el jar con dependencias esté generado:
```bash
jpackage --input target/ \
  --name SystemDashboard \
  --main-jar system-dashboard-1.0.0.jar \
  --main-class com.dashboard.Main \
  --type exe \
  --win-shortcut \
  --win-menu
```

## Estructura del proyecto
```
src/main/java/com/dashboard/
├── Main.java              # Punto de entrada (launcher)
├── App.java                # Application principal de JavaFX
├── components/
│   └── ParticleBackground.java   # Fondo animado de partículas conectadas
└── util/                   # (vacío) — acá va todo lo relacionado a leer métricas con OSHI

src/main/resources/styles/
└── dark-premium.css        # Paleta y estilos base (glass, sidebar, cards, botones)
```

## Siguientes pasos sugeridos
1. Crear `util/SystemMetrics.java` usando OSHI para leer CPU, RAM, disco y red.
2. Armar el layout principal (sidebar + header + grid de tarjetas) sobre el `StackPane` en `App.java`.
3. Conectar `ParticleBackground.setActivityLevel()` al % de uso de CPU real, para que el fondo reaccione a la carga del sistema.
4. Agregar las gráficas (sparklines / area charts) usando `LineChart` de JavaFX o dibujando a mano en `Canvas` para más control visual.
5. Micro-animaciones: usar `Timeline` para el "count-up" de números y `ScaleTransition` para el efecto hover de las tarjetas.
