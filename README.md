# trabajo-gestion-gallinero

# 🥚 Sistema de Gestión Avícola (`trabajo-gestion-gallinero`)

Aplicación web progresiva (PWA) instalable en Android e iOS para el control integral de producción, métricas avícolas, sanidad y finanzas de un gallinero de 700 aves ponedoras. Desarrollado como proyecto práctico aplicando arquitectura en capas, diseño de bases de datos relacionales, patrones de diseño y algoritmos clásicos.

---

## 📋 Funcionalidades Principales

- **Registro de Producción Diaria:** Carga rápida desde el celular de la cantidad de huevos recolectados por fecha y lote, clasificación por tamaño de maple (`prepostura`, `medianito`, `mediano`, `grande`, `extra`, `jumbo`) y control de bajas del lote.
- **Métricas Avícolas y Postura Semanal:** Cálculo automático de porcentaje de postura diaria y semanal, promedio móvil y seguimiento de la curva de producción según las semanas de vida del lote (fecha de nacimiento: 22/07/2026).
- **Control Sanitario y Vacunación:** Registro histórico y futuro de vacunaciones, dosis/vía aplicada y alertas automáticas de próximas fechas de refuerzo.
- **Gestión de Alimento e Insumos:** Registro de compras de alimento por bolsas de 25 kg (fecha, tipo, cantidad de bolsas, precio y proveedor) con cálculo automático de kilogramos totales consumidos.
- **Gestión Comercial y Balance Financiero:** Registro de ventas diarias por maples de 30 huevos, carga de gastos operativos y cálculo en tiempo real de ingresos brutos, egresos, presupuesto actual y estado financiero (ganancia o pérdida).
- **Dashboard y Gráficos de Evolución:** Visualización de tendencias históricas de postura semanal, producción diaria, ventas y balance entre gastos y ganancias mediante gráficos interactivos.
- **Alertas de Rendimiento y Sanidad:** Notificaciones automáticas ante caídas significativas en el porcentaje de postura semanal o proximidad de vacunaciones programadas.

---

## 🛠️ Stack Tecnológico y Arquitectura

El sistema está dividido en tres capas desacopladas comunicadas mediante una API REST en formato JSON:

- **Base de Datos (`PostgreSQL`):** Esquema normalizado (`gallinero`) con dominios personalizados (`tipo_maple`), claves primarias subrogadas y compuestas, índices de consulta y `TRIGGER`s para actualización automática de población activa y validación de producción diaria.
- **Backend Core (`Java 17` + `Maven`):** API HTTP liviana, persistencia con `JDBC` (`PreparedStatement` y transacciones), cálculo de balances y estado de ganancia/pérdida en la capa de servicios, testing con `JUnit 5` y patrones de diseño GoF (**DAO**, **Factory**, **Strategy**, **Observer**).
- **Frontend Web PWA (`Python` + `Flask` + `HTML/CSS`):** Interfaz responsiva *mobile-first* instalable en Android e iOS para carga rápida de datos y visualización de gráficos con `Chart.js`.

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
│   ├── schema.sql               # Esquema gallinero, tablas normalizadas, restricciones e índices
│   ├── triggers.sql             # Actualización automática de población y validación de producción
│   ├── seed.sql                 # Datos iniciales (lote 1 - nacimiento 22/07/2026)
│   └── migrations/              # Evoluciones versionadas del esquema
│
├── backend/                     # Núcleo de negocio y API REST (Java 17 + Maven + JDBC)
│   ├── pom.xml                  # Dependencias (PostgreSQL JDBC, Gson, JUnit 5, servidor HTTP)
│   └── src/
│       ├── main/
│       │   ├── java/com/gallinero/
│       │   │   ├── App.java         # Arranque del servidor HTTP
│       │   │   ├── config/          # Conexión JDBC y lectura de configuración
│       │   │   ├── controller/      # Endpoints REST en formato JSON
│       │   │   ├── service/         # Reglas de negocio (postura, balance y estado financiero)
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
│   ├── arquitectura.png         # Diagrama de 3 capas (PWA → API Java → PostgreSQL)
│   ├── api.md                   # Contrato de endpoints REST
│   ├── modelo-datos.md          # Diagrama Entidad-Relación (DER)
│   └── patrones.md              # Diseño UML de los patrones aplicados
│
└── scripts/                     # Automatización local
    ├── init_db.sh               # Inicializa la base de datos y ejecuta los scripts SQL
    └── run.sh                   # Levanta el backend en Java y el frontend en Flask
