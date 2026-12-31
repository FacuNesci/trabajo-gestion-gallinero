# 🥚 Sistema de Gestión Avícola (`trabajo-gestion-gallinero`)

Sistema integral de gestión para establecimientos avícolas de postura, diseñado para el control diario de producción de huevos, métricas de rendimiento semanal, calendario sanitario y balance financiero. Desarrollado como proyecto práctico aplicando arquitectura en capas, diseño de bases de datos relacionales en PostgreSQL, programación orientada a objetos en Java con JDBC, pruebas unitarias y patrones de diseño.

---

## 📋 Funcionalidades Principales

- **Gestión de Lotes y Población:** Registro de lotes de aves ponedoras con fecha de nacimiento, cálculo automático de semanas de vida, seguimiento de población activa y registro de bajas/mortalidad con actualización automática en base de datos.
- **Registro de Producción Diaria:** Carga de producción por fecha y lote, ingreso de huevos por tamaño (`prepostura`, `medianito`, `mediano`, `grande`, `extra`, `jumbo`) y cálculo automático del total de huevos y de los maples (`total ÷ 30`) con validación de consistencia.
- **Métricas Avícolas y Postura Semanal:** Cálculo de porcentaje de postura diaria y semanal (últimos 7 días), detección de picos y mínimos históricos de producción por lote.
- **Control Sanitario y Vacunación:** Registro histórico de aplicaciones sanitarias (tipo de vacuna, dosis/vía, costo, observaciones), consulta de historial por lote y alertas de próximas dosis o refuerzos programados.
- **Gestión Comercial y Financiera:** Registro de compras de alimento por bolsa, gastos operativos generales y pedidos/ventas de maples por clasificación, con reportes analíticos mensuales de ingresos, egresos y balance neto.

---

## 🛠️ Stack Tecnológico y Arquitectura

El proyecto sigue una arquitectura modular en capas que separa la persistencia relacional, la lógica de negocio y la futura exposición web:

- **Base de Datos (`PostgreSQL`):**
  - Esquema normalizado (`gallinero`) con dominios personalizados (`tipo_maple`), claves primarias subrogadas y compuestas (`(fecha_produccion, nro_lote)`), restricciones `CHECK` e índices de consulta.
  - **Triggers y Funciones PL/pgSQL:** Actualización automática de `cant_gallinas_actual` ante bajas (`trg_baja_gallina`) y validación de la coherencia entre huevos por tamaño, total de huevos y maples en la producción diaria (`trg_produccion_validar`).
  - **Vistas Analíticas SQL:** Consultas agregadas con `EXTRACT`, `GROUP BY`, `INNER JOIN` y `LEFT JOIN` para resumen productivo por lote (`v_resumen_productivo_por_lote`), estado sanitario (`v_estado_sanitario_lotes`), ventas por tamaño de maple (`v_ventas_por_tipo_maple`), flujo mensual (`v_ingresos_mensuales`, `v_egresos_alimento_mensual`, `v_gastos_generales_mensual`, `v_egresos_vacunacion_mensual`) y balance neto mensual (`v_balance_mensual`).
- **Backend Core (`Java 17` + `Maven` + `JDBC`):**
  - Acceso a datos desacoplado mediante el patrón **DAO** (`LoteDAO`, `ProduccionDAO`, `VacunacionDAO`) con implementaciones JDBC puras (`PreparedStatement`, manejo transaccional explícito con `commit`/`rollback` y `try-with-resources`).
  - Capa de servicios (`LoteService`, `ProduccionService`, `VacunacionService`) con inyección de dependencias por constructor, validaciones de negocio y manejo preciso de decimales con `BigDecimal`.
  - Documentación técnica completa con **Javadoc** en modelos, interfaces, repositorios y servicios.
  - **Testing (`JUnit 5`):** Pruebas unitarias aisladas de la lógica de negocio utilizando implementaciones *Stub* en memoria (`LoteDAOStub`, `ProduccionDAOStub`).
- **Capa Web y Extensibilidad (Planificada):**
  - Exposición REST en Java e interfaz web progresiva (PWA) *mobile-first* en **Python + Flask** con gráficos en `Chart.js`, junto con incorporación progresiva de patrones GoF (**Factory**, **Strategy**, **Observer**).

---

## 📂 Estructura del Proyecto

```text
trabajo-gestion-gallinero/
├── .env.example                 # Plantilla de variables de entorno globales
├── .gitignore                   # Exclusión de credenciales, compilados y archivos locales
├── LICENSE                      # Licencia MIT
├── README.md                    # Documentación general del proyecto
│
├── database/                    # Capa de datos (PostgreSQL)
│   ├── schema.sql               # Esquema gallinero, dominios, tablas normalizadas e índices
│   ├── triggers.sql             # Funciones y triggers de población y validación de producción
│   ├── views.sql                # Vistas analíticas productivas, sanitarias y financieras
│   └── seed.sql                 # Datos iniciales de prueba y carga histórica
│
├── backend/                     # Núcleo de negocio y persistencia (Java 17 + Maven + JDBC)
│   ├── pom.xml                  # Configuración Maven y dependencias (PostgreSQL JDBC, JUnit 5)
│   └── src/
│       ├── main/
│       │   ├── java/com/gallinero/
│       │   │   ├── App.java             # Punto de entrada de la aplicación
│       │   │   ├── config/              # Configuración y conexión JDBC (DatabaseConfig)
│       │   │   ├── model/               # Entidades del dominio (Lote, Produccion, Vacunacion)
│       │   │   ├── repository/          # Interfaces DAO e implementaciones JDBC
│       │   │   └── service/             # Lógica de negocio y reglas de validación
│       │   └── resources/
│       │       └── db.properties.example
│       └── test/
│           └── java/com/gallinero/      # Pruebas unitarias JUnit 5 y DAOs Stub
│
├── frontend/                    # Interfaz web PWA (Python + Flask - próxima etapa)
│   ├── requirements.txt
│   ├── run.py
│   └── app/
│
└── docs/                        # Documentación técnica y diagramas
    ├── api.md
    ├── modelo-datos.md
    └── patrones.md
