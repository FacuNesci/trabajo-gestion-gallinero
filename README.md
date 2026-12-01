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

