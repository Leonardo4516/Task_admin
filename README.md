# System Dashboard

Monitor de sistema en JavaFX con estilo dark premium + glassmorphism + fondo de partículas animadas. Arquitectura hexagonal (Ports & Adapters).

## Arquitectura

```
com.dashboard
├── domain/                          # Núcleo — sin dependencias externas
│   ├── model/                       # Entidades puras: CpuMetric, MemoryMetric, etc.
│   └── port/
│       ├── in/                      # Puertos de entrada (casos de uso)
│       │   ├── GetSystemMetricsUseCase.java
│       │   ├── GetProcessListUseCase.java
│       │   └── GetHistoricalMetricsUseCase.java
│       └── out/                     # Puertos de salida (interfaces)
│           ├── SystemMetricsProvider.java
│           ├── MetricsHistoryRepository.java
│           └── AlertNotifier.java
│
├── application/                     # Implementa los casos de uso
│   └── service/
│       ├── SystemMetricsService.java
│       └── ProcessMonitorService.java
│
├── infrastructure/                  # Adaptadores — JavaFX y OSHI viven aquí
│   ├── adapter/
│   │   ├── out/
│   │   │   ├── oshi/                # Implementación de SystemMetricsProvider usando OSHI
│   │   │   │   └── OshiSystemMetricsAdapter.java
│   │   │   └── persistence/         # Implementación de MetricsHistoryRepository (en memoria)
│   │   │       └── InMemoryMetricsHistoryRepository.java
│   │   └── in/
│   │       └── javafx/              # Adaptador de entrada: UI llama a los casos de uso
│   │           ├── DashboardController.java
│   │           ├── views/           # Vistas: sidebar, header, cards, charts
│   │           └── components/      # ParticleBackground y demás componentes visuales
│   └── config/
│       └── DependencyInjector.java  # Wiring manual: conecta adapters con los puertos
│
└── Main.java / App.java             # Punto de entrada, arma el grafo de dependencias y lanza JavaFX
```

### Reglas de dependencia

- `domain/` no importa NADA de `infrastructure/`, ni de JavaFX, ni de OSHI.
- `application/` solo depende de `domain/` (sus modelos y sus puertos).
- `infrastructure/` es la única capa que conoce JavaFX y OSHI, y depende de `domain/` y `application/`.
- Toda comunicación entre capas pasa por interfaces (los puertos), nunca por clases concretas.

### Flujo de datos

```
JavaFX UI → DashboardController → SystemMetricsService → OshiSystemMetricsAdapter (OSHI)
                                          └── InMemoryMetricsHistoryRepository (histórico)
```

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

## Tests

```bash
mvn test
```

Tests unitarios en `src/test/` cubriendo `domain/` y `application/` (100% sin JavaFX ni OSHI real, usando mocks de puertos).

## Convención de commits

Se usa [Conventional Commits](://www.conventionalcommits.org/):

- `feat:` — nueva funcionalidad
- `fix:` — corrección de bug
- `refactor:` — cambio de estructura que no altera comportamiento
- `test:` — agregar o corregir tests
- `docs:` — documentación
- `chore:` — mantenimiento (dependencias, config, etc.)
- `perf:` — mejora de performance

Ejemplos:
```
feat(domain): agrega modelo SystemSnapshot
feat(infrastructure): implementa OshiSystemMetricsAdapter
refactor(application): extrae lógica de polling a SystemMetricsService
docs: actualiza README con estructura hexagonal
```

## Estrategia de ramas

```
main                        ← protegida, solo merge desde develop
└── develop                 ← integración, donde se mergean las features
    └── feature/hexagonal-migration   ← esta migración inicial
        ├── feature/backend-metrics-engine  ← Persona A (motor de datos)
        └── feature/ui-dashboard-layout     ← Persona B (experiencia visual)
```

### Flujo

1. `git checkout -b feature/<nombre> develop`
2. Trabajar y commitear con Conventional Commits
3. `git push origin feature/<nombre>`
4. Abrir PR de `feature/<nombre>` → `develop`
5. Revisar, mergear y borrar la rama feature

## División de trabajo (2 personas)

### Persona A — "Motor de datos" (domain + application + infrastructure/out)
- Modelar entidades de dominio (`SystemSnapshot`, `CpuMetric`, etc.)
- Implementar casos de uso en `application/service/`
- Construir `OshiSystemMetricsAdapter` (lectura real de CPU/RAM/disco/red)
- Implementar repositorio histórico de métricas (para gráficas de tendencia)
- Rama: `feature/backend-metrics-engine`

### Persona B — "Experiencia visual" (infrastructure/adapter/in/javafx)
- Layout principal: sidebar, header, bento grid de tarjetas
- Integrar y pulir `ParticleBackground` conectándolo a `activityLevel` real (vía el puerto)
- Implementar gráficas (sparklines, area charts) y micro-animaciones (count-up, hover, fade-in)
- Aplicar y extender el CSS dark premium + glassmorphism
- Rama: `feature/ui-dashboard-layout`

Ambas personas consumen los mismos puertos (`GetSystemMetricsUseCase`, etc.), definidos y congelados al final de la migración — eso permite trabajar en paralelo sin bloquearse mutuamente.

## Siguientes pasos sugeridos

1. **Persona A**: Conectar `OshiSystemMetricsAdapter` a métricas reales de red y disco (actualmente placeholders).
2. **Persona B**: Construir las vistas en `infrastructure/adapter/in/javafx/views/` (sidebar, header, bento grid).
3. **Persona B**: Agregar sparklines/area charts usando `LineChart` de JavaFX o `Canvas`.
4. **Persona B**: Micro-animaciones: `Timeline` para count-up de números, `ScaleTransition` para hover de tarjetas.
5. **Común**: Conectar `ParticleBackground.setActivityLevel()` al % de uso de CPU real.