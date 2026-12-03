# ServiRutas Colombia S.A.S.

Sistema de escritorio para la gestión logística de una empresa de mensajería: cotización de envíos, asignación de repartidores y vehículos con validación automática de capacidad, control de intentos de entrega, reenvíos, recogida en bodega y trazabilidad completa.

Proyecto final — **Programación Avanzada 2026-3**, Universidad Distrital Francisco José de Caldas.

| | |
|---|---|
| **Autores** | Juan Sebastian Vasquez Ortiz — 20242020285 |
| | Juan Jose Zúñiga Murcia — 20251020043 |
| **Lenguaje** | Java puro (sin frameworks ni gestores de dependencias) |
| **Interfaz** | Java Swing |
| **Informe técnico** | [`informe/main.pdf`](informe/main.pdf) |

## Capturas

<p align="center">
  <img src="informe/imagenes/02_dashboard_admin.png" width="48%">
  <img src="informe/imagenes/15_desglose_cotizacion.png" width="48%">
</p>
<p align="center">
  <img src="informe/imagenes/07_manifiesto_capacidad_llena.png" width="48%">
  <img src="informe/imagenes/25_rastreo_publico_trazabilidad.png" width="48%">
</p>

## Funcionalidades principales

- **Cotización con desglose real**: tarifa base, excedente de distancia, peso real vs. peso volumétrico, recargos por frágil/seguro/contra entrega y descuento por reenvío.
- **Tres modalidades de envío** (Estándar, Exprés Prioritaria, Carga Pesada) mediante el patrón *Strategy*.
- **Ciclo de 3 intentos de entrega**: el repartidor reporta novedades (cliente ausente, dirección incorrecta, otra), y al tercer fallo el envío queda bloqueado hasta que el cliente decide.
- **Dos alternativas tras agotar los intentos**: solicitar un reenvío (con descuento comercial) o recoger el paquete en bodega, modeladas con el patrón *State*.
- **Flota y manifiestos con validación automática de capacidad**: cada vehículo tiene un peso, volumen y cantidad de paquetes máximos configurados por el administrador; el sistema rechaza automáticamente cualquier asignación que los supere.
- **Parámetros de tarifa editables** desde la interfaz, sin recompilar el programa.
- **Persistencia con respaldo transaccional**: intenta guardar en SQLite si el driver está disponible, y siempre escribe además un respaldo atómico en un archivo de texto, para no perder información entre ejecuciones.
- **Rastreo público de guías** con trazabilidad completa, sin necesidad de iniciar sesión.

## Estructura del proyecto

```
ServiRutas/
├── src/
│   ├── model/              # Entidades: Usuario, Cliente, Repartidor, Vehiculo, Envio, Paquete...
│   ├── service/            # Lógica de negocio central (LogisticaService)
│   ├── repository/         # Acceso a datos en memoria + persistencia
│   ├── persistence/        # Conexión y esquema SQLite
│   ├── controller/         # Capa intermedia entre la UI y el servicio
│   ├── validation/         # Validación de capacidad de vehículos
│   ├── patterns/
│   │   ├── strategy/       # Cálculo de tarifas (Strategy)
│   │   └── state/          # Ciclo de vida de un envío (State)
│   ├── ui/                 # Paneles Swing (Admin, Cliente, Repartidor)
│   └── test/               # Suite de pruebas automatizadas
├── data/                   # Datos de demostración (tarifas y respaldo de datos)
└── informe/                # Informe técnico en LaTeX (main.tex) y PDF (main.pdf)
```

## Cómo compilar y ejecutar

No requiere Maven, Gradle ni ninguna dependencia externa — solo un JDK.

```bash
# Compilar
javac -d out $(find src -name "*.java")

# Ejecutar
java -cp out ui.ServiRutasApp
```

También se puede abrir con cualquier IDE de Java (VS Code con el *Extension Pack for Java*, IntelliJ IDEA, etc.) ejecutando directamente la clase `ui.ServiRutasApp`.

### Pruebas automatizadas

```bash
java -cp out test.PruebasIntegralesServiRutas
```

## Informe técnico

El análisis detallado del sistema —arquitectura, explicación clase por clase, lógica interna de cálculo de tarifas y validación de capacidad, integración con SQL, y un recorrido completo de casos de uso con capturas reales— está en [`informe/main.pdf`](informe/main.pdf) (fuente en [`informe/main.tex`](informe/main.tex)).
