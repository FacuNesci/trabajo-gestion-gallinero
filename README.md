# trabajo-gestion-gallinero

# 🥚 Sistema de Gestión Avícola (`trabajo-gestion-gallinero`)

Aplicación para el control integral de producción, métricas avícolas y finanzas de un gallinero de +700 aves ponedoras. Desarrollado como proyecto práctico aplicando arquitectura en capas, diseño de bases de datos relacionales, patrones de diseño y algoritmos clásicos.

---

## 📋 Funcionalidades Principales

* **Registro de Producción Diaria:** Carga de cantidad de huevos recolectados por fecha y control de bajas del lote.
* **Métricas Avícolas:** Cálculo automático de porcentaje de postura diaria, promedio móvil semanal y seguimiento de la curva de producción según la edad del lote (fecha de nacimiento: 22/07/2026).
* **Gestión Comercial y Ganancias:** Registro de ventas diarias por modalidad (maple, cajón, docena), control de gastos operativos y cálculo de ganancia neta real.
* **Dashboard y Evolución:** Visualización de tendencias históricas de postura, producción y ventas mediante gráficos interactivos.
* **Alertas de Rendimiento:** Notificaciones automáticas ante caídas significativas en el porcentaje de postura semanal.

---

## 🛠️ Stack Tecnológico y Arquitectura

El sistema está dividido en tres capas desacopladas comunicadas mediante una API REST en formato JSON:

* **Base de Datos (`PostgreSQL`):** Esquema normalizado con integridad referencial, vistas analíticas para promedios móviles y `TRIGGER`s para actualización automática de stock y población activa.
* **Backend Core (`Java` + `Maven`):** API HTTP liviana, persistencia con `JDBC` (`PreparedStatement` y transacciones), testing con `JUnit 5`, patrones de diseño GoF ((posibles)**DAO**, **Factory**, **Strategy**, **Observer**) y algoritmos de optimización.
* **Frontend Web (`Python` + `Flask` + `HTML/CSS`):** Interfaz responsiva enfocada en usabilidad móvil para carga rápida de datos y visualización de gráficos con `Chart.js`.

---

## 📂 Estructura del Proyecto

