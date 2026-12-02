# trabajo-gestion-gallinero

# 🥚 Sistema de Gestión Avícola (`trabajo-gestion-gallinero`)

Aplicación para el control integral de producción, métricas avícolas, sanidad y finanzas de un gallinero de +700 aves ponedoras. Desarrollado como proyecto práctico aplicando arquitectura en capas, diseño de bases de datos relacionales, patrones de diseño y algoritmos clásicos.

---

## 📋 Funcionalidades Principales

- **Registro de Producción Diaria:** Carga de cantidad de huevos recolectados por fecha, huevos rotos y control de bajas del lote.
- **Métricas Avícolas y Postura Semanal:** Cálculo automático de porcentaje de postura diaria y semanal, promedio móvil y seguimiento de la curva de producción según las semanas de vida del lote (fecha de nacimiento: 22/07/2026).
- **Control Sanitario y Vacunación:** Registro de fechas de vacunación, dosis/vía aplicada y alertas automáticas de próximas fechas de refuerzo.
- **Gestión de Alimento e Insumos:** Registro detallado de compras de alimento (fecha, tipo, kilogramos/bolsas, costo y proveedor) para controlar el consumo del plantel.
- **Gestión Comercial y Balance Financiero:** Registro de ventas diarias por modalidad (maple, cajón, docena), carga de gastos operativos (alimento, vacunas, insumos) y cálculo automático de ingresos brutos vs. ganancia neta real.
- **Dashboard y Gráficos de Evolución:** Visualización de tendencias históricas de postura semanal, producción diaria, ventas y balance entre gastos y ganancias mediante gráficos interactivos.
- **Alertas de Rendimiento y Sanidad:** Notificaciones automáticas ante caídas significativas en el porcentaje de postura semanal o proximidad de vacunaciones programadas.

---

## 🛠️ Stack Tecnológico y Arquitectura

El sistema está dividido en tres capas desacopladas comunicadas mediante una API REST en formato JSON:

- **Base de Datos (`PostgreSQL`):** Esquema normalizado con integridad referencial, vistas analíticas para promedios semanales y balance de gastos/ganancias, y `TRIGGER`s para actualización automática de población activa.
- **Backend Core (`Java` + `Maven`):** API HTTP liviana, persistencia con `JDBC` (`PreparedStatement` y transacciones), testing con `JUnit 5`, patrones de diseño GoF (posibles **DAO**, **Factory**, **Strategy**, **Observer**) y algoritmos de optimización.
- **Frontend Web (`Python` + `Flask` + `HTML/CSS`):** Interfaz responsiva enfocada en usabilidad móvil para carga rápida de datos y visualización de gráficos con `Chart.js`.


---
## 📂 Estructura del Proyecto

```text
trabajo-gestion-gallinero/
├── .env.example                 # Plantilla de variables de entorno globales
├── .gitignore                   # Exclusión de credenciales, compilados y entornos virtuales
├── LICENSE                      # Licencia MIT
├── README.md                    # Documentación general del proyecto
│
├── database/                    # Capa de datos (PostgreSQL)
│   ├── schema.sql               # Tablas normalizadas y restricciones de integridad
│   ├── views.sql                # Vistas analíticas (postura semanal, balance ingresos/gastos)
│   ├── triggers.sql             # Actualización automática de población activa
│   ├── seed.sql                 # Datos de prueba iniciales (lote 22/07/2026)
│   └── migrations/              # Evoluciones versionadas del esquema
│
├── backend/                     # Núcleo de negocio y API REST (Java 17 + Maven + JDBC)
│   ├── pom.xml                  # Dependencias (PostgreSQL JDBC, JUnit 5, servidor HTTP)
│   └── src/
│       ├── main/
│       │   ├── java/com/gallinero/
│       │   │   ├── App.java         # Arranque del servidor HTTP
│       │   │   ├── config/          # Conexión JDBC y lectura de configuración
│       │   │   ├── controller/      # Endpoints REST en formato JSON
│       │   │   ├── service/         # Reglas de negocio (postura, balances)
│       │   │   ├── repository/      # Patrón DAO (PreparedStatement y transacciones)
│       │   │   ├── model/           # Entidades del dominio (Lote, Produccion, Venta, etc.)
│       │   │   ├── dto/             # Objetos de transferencia (request/response)
│       │   │   ├── factory/         # Patrón Factory para conexiones y objetos
│       │   │   ├── strategy/        # Patrón Strategy (cálculo de precios y curva de postura)
│       │   │   └── observer/        # Patrón Observer (alertas de caídas y vacunaciones)
│       │   └── resources/
│       │       └── db.properties.example
│       └── test/
│           └── java/com/gallinero/  # Pruebas unitarias con JUnit 5
│
├── frontend/                    # Interfaz web PWA instalable en Android e iOS (Python + Flask)
│   ├── requirements.txt         # Dependencias (Flask, requests, python-dotenv)
│   ├── run.py                   # Punto de entrada de la aplicación web
│   ├── .env.example             # Variables de entorno del frontend
│   └── app/
│       ├── __init__.py          # Application factory (create_app)
│       ├── routes/              # Blueprints por módulo (dashboard, produccion, sanidad, alimento, ventas)
│       ├── services/
│       │   └── api_client.py    # Cliente HTTP hacia la API en Java
│       ├── static/
│       │   ├── css/styles.css   # Estilos responsivos mobile-first
│       │   ├── js/app.js        # Registro del Service Worker y navegación
│       │   ├── js/charts.js     # Gráficos de evolución con Chart.js
│       │   ├── icons/           # Íconos PWA (192x192, 512x512, apple-touch-icon)
│       │   ├── manifest.json    # Configuración de instalación PWA
│       │   └── service-worker.js # Caché básica de recursos estáticos
│       └── templates/           # Vistas HTML con Jinja2 (base, dashboard, produccion, sanidad, alimento, ventas)
│
├── docs/                        # Documentación técnica y arquitectura
│   ├── arquitectura.md          # Diagrama de 3 capas (PWA → API Java → PostgreSQL)
│   ├── api.md                   # Contrato de endpoints REST
│   ├── modelo-datos.md          # Diagrama Entidad-Relación (DER) y vistas
│   └── patrones.md              # Diseño UML de los patrones aplicados
│
└── scripts/                     # Automatización local
    ├── init_db.sh               # Inicializa la base de datos y ejecuta los scripts SQL
    └── run.sh                   # Levanta el backend en Java y el frontend en Flask


## 🏗️ Arquitectura

![Arquitectura del Sistema](docs/arquitectura.png)

