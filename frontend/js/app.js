(function (global) {
    "use strict";

    const MESES = [
        "Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio",
        "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre"
    ];

    const DECIMALES = new Set([
        "cantidadMaples", "precioPorBolsa", "monto", "precioPorMaple",
        "totalIngresos", "totalMaples", "precioAlimentos", "totalGastado",
        "cantMaples", "promedioHuevos", "ingresoTotal", "totalAlimento",
        "totalGastosGenerales", "totalVacunacion", "balanceNeto", "totalIngresosVentas",
        "totalEgresosAlimento", "totalEgresosVacunacion", "totalEgresos"
    ]);

    const POSTURA_IDEAL = 92;

    const RAZAS = [
        { valor: "RHODE_ISLAND_RED", etiqueta: "Rhode Island Red" },
        { valor: "LOHMANN_BROWN", etiqueta: "Lohmann Brown" }
    ];

    const ETIQUETAS_TIPO_MAPLE = {
        prepostura: "Prepostura",
        medianito: "Chico",
        mediano: "Mediano",
        grande: "Grande",
        extra: "Extra",
        jumbo: "Jumbo"
    };

    const TIPOS_MAPLE = [
        "prepostura", "medianito", "mediano", "grande", "extra", "jumbo"
    ].map(function (tipo) {
        return { valor: tipo, etiqueta: ETIQUETAS_TIPO_MAPLE[tipo] };
    });

    const ESTADOS_PEDIDO = [
        { valor: "PENDIENTE", etiqueta: "Entrega pendiente" },
        { valor: "ENTREGADO", etiqueta: "Entregado" },
        { valor: "VENDIDO", etiqueta: "Vendido" }
    ];

    const ESTILOS_ESTADO_PEDIDO = {
        PENDIENTE: "pendiente",
        ENTREGADO: "entregado",
        VENDIDO: "vendido"
    };

    const ETIQUETAS_ESTADO_PEDIDO = {
        PENDIENTE: "Entrega pendiente",
        ENTREGADO: "Entregado",
        VENDIDO: "Vendido"
    };

    let mensajeSesionPendiente = "";
    let graficoPosturaActivo = null;

    function fechaHoy() {
        const ahora = new Date();
        const anio = ahora.getFullYear();
        const mes = String(ahora.getMonth() + 1).padStart(2, "0");
        const dia = String(ahora.getDate()).padStart(2, "0");
        return anio + "-" + mes + "-" + dia;
    }

    function crearElemento(etiqueta, atributos, contenido) {
        const nodo = document.createElement(etiqueta);
        if (atributos) {
            Object.keys(atributos).forEach(function (clave) {
                const valor = atributos[clave];
                if (valor === null || valor === undefined || valor === false) {
                    return;
                }
                if (clave === "clase") {
                    nodo.className = valor;
                } else if (clave === "texto") {
                    nodo.textContent = valor;
                } else {
                    nodo.setAttribute(clave, valor === true ? "" : String(valor));
                }
            });
        }
        if (contenido !== undefined && contenido !== null) {
            const hijos = Array.isArray(contenido) ? contenido : [contenido];
            hijos.forEach(function (hijo) {
                if (hijo !== null && hijo !== undefined) {
                    nodo.appendChild(typeof hijo === "string" ? document.createTextNode(hijo) : hijo);
                }
            });
        }
        return nodo;
    }

    function crearColumna(clave, etiqueta, tipo, obtener) {
        return { clave: clave, etiqueta: etiqueta, tipo: tipo, obtener: obtener };
    }

    function columnaPeriodo() {
        return crearColumna("periodo", "Período", null, function (fila) {
            const nombreMes = MESES[Number(fila.mes) - 1] || ("Mes " + fila.mes);
            return nombreMes + " " + fila.anio;
        });
    }

    const MODULOS = {
        lotes: {
            titulo: "Lotes",
            descripcion: "Registrá y consultá las camadas, razas y población activa del gallinero.",
            ruta: "/api/lotes",
            campos: [
                { nombre: "nroLote", etiqueta: "Número de lote", tipo: "number", requerido: true, min: "1", paso: "1" },
                { nombre: "fechaNacimiento", etiqueta: "Fecha de nacimiento", tipo: "date", requerido: true, max: fechaHoy(), valorPorDefecto: fechaHoy() },
                { nombre: "cantidadGallinasInicial", etiqueta: "Gallinas iniciales", tipo: "number", requerido: true, min: "1", paso: "1" },
                { nombre: "cantGallinasActual", etiqueta: "Gallinas actuales (opcional)", tipo: "number", min: "0", paso: "1", opcional: true, ayuda: "Si se deja vacío se usa la cantidad inicial." },
                { nombre: "raza", etiqueta: "Raza", tipo: "select", requerido: true, opciones: RAZAS }
            ],
            columnas: [
                crearColumna("nroLote", "N° de lote"),
                crearColumna("fechaNacimiento", "Nacimiento"),
                crearColumna("cantidadGallinasInicial", "Iniciales"),
                crearColumna("cantGallinasActual", "Actuales"),
                crearColumna("raza", "Raza"),
                crearColumna("semanasDeVida", "Semanas de vida")
            ]
        },
        produccion: {
            titulo: "Producción diaria",
            descripcion: "Cargá los huevos recolectados por tamaño y lote; los maples se calculan automáticamente.",
            ruta: "/api/produccion",
            ayuda: "Ingresá los huevos por cada tamaño. El total y la cantidad de maples (total ÷ 30) se calculan automáticamente; los tamaños vacíos cuentan como 0.",
            calcular: actualizarCalculoProduccion,
            campos: [
                { nombre: "fechaProduccion", etiqueta: "Fecha de producción", tipo: "date", requerido: true, max: fechaHoy(), valorPorDefecto: fechaHoy() },
                { nombre: "nroLote", etiqueta: "Número de lote", tipo: "number", requerido: true, min: "1", paso: "1" },
                { nombre: "huevosJumbo", etiqueta: "Huevos jumbo", tipo: "number", min: "0", paso: "1", placeholder: "0", maplesHuevos: true },
                { nombre: "huevosExtra", etiqueta: "Huevos extra", tipo: "number", min: "0", paso: "1", placeholder: "0", maplesHuevos: true },
                { nombre: "huevosGrande", etiqueta: "Huevos grande", tipo: "number", min: "0", paso: "1", placeholder: "0", maplesHuevos: true },
                { nombre: "huevosMediano", etiqueta: "Huevos mediano", tipo: "number", min: "0", paso: "1", placeholder: "0", maplesHuevos: true },
                { nombre: "huevosMedianito", etiqueta: "Huevos chico", tipo: "number", min: "0", paso: "1", placeholder: "0", maplesHuevos: true },
                { nombre: "huevosPrepostura", etiqueta: "Huevos prepostura", tipo: "number", min: "0", paso: "1", placeholder: "0", maplesHuevos: true },
                { nombre: "cantidadHuevos", etiqueta: "Total de huevos", tipo: "number", soloLectura: true, valorPorDefecto: "0" },
                { nombre: "cantidadMaples", etiqueta: "Cantidad de maples (÷ 30)", tipo: "number", soloLectura: true, valorPorDefecto: "0" }
            ],
            columnas: [
                crearColumna("fechaProduccion", "Fecha"),
                crearColumna("nroLote", "Lote"),
                crearColumna("cantidadHuevos", "Huevos"),
                crearColumna("cantidadMaples", "Maples"),
                crearColumna("huevosJumbo", "Jumbo", null, function (fila) {
                    return formatearHuevosYMaples(fila.huevosJumbo);
                }),
                crearColumna("huevosExtra", "Extra", null, function (fila) {
                    return formatearHuevosYMaples(fila.huevosExtra);
                }),
                crearColumna("huevosGrande", "Grande", null, function (fila) {
                    return formatearHuevosYMaples(fila.huevosGrande);
                }),
                crearColumna("huevosMediano", "Mediano", null, function (fila) {
                    return formatearHuevosYMaples(fila.huevosMediano);
                }),
                crearColumna("huevosMedianito", "Chico", null, function (fila) {
                    return formatearHuevosYMaples(fila.huevosMedianito);
                }),
                crearColumna("huevosPrepostura", "Prepostura", null, function (fila) {
                    return formatearHuevosYMaples(fila.huevosPrepostura);
                })
            ]
        },
        bajas: {
            titulo: "Bajas de gallinas",
            descripcion: "Registrá las bajas por lote; la población activa se actualiza automáticamente.",
            ruta: "/api/bajas",
            campos: [
                { nombre: "nroLote", etiqueta: "Número de lote", tipo: "number", requerido: true, min: "1", paso: "1" },
                { nombre: "fechaBaja", etiqueta: "Fecha de baja", tipo: "date", requerido: true, max: fechaHoy(), valorPorDefecto: fechaHoy() },
                { nombre: "cantidadBajas", etiqueta: "Cantidad de bajas", tipo: "number", requerido: true, min: "1", paso: "1" },
                { nombre: "motivo", etiqueta: "Motivo (opcional)", tipo: "text", opcional: true, placeholder: "Ej.: mortalidad, descarte" }
            ],
            columnas: [
                crearColumna("idBaja", "ID"),
                crearColumna("nroLote", "Lote"),
                crearColumna("fechaBaja", "Fecha"),
                crearColumna("cantidadBajas", "Bajas"),
                crearColumna("motivo", "Motivo")
            ]
        },
        vacunaciones: {
            titulo: "Vacunaciones",
            descripcion: "Llevá el registro de vacunas aplicadas, costos y próximos refuerzos por lote.",
            ruta: "/api/vacunacion",
            campos: [
                { nombre: "nroLote", etiqueta: "Número de lote", tipo: "number", requerido: true, min: "1", paso: "1" },
                { nombre: "fechaVacunacion", etiqueta: "Fecha de vacunación", tipo: "date", requerido: true, max: fechaHoy(), valorPorDefecto: fechaHoy() },
                { nombre: "tipoVacuna", etiqueta: "Tipo de vacuna", tipo: "text", requerido: true, placeholder: "Ej.: Newcastle" },
                { nombre: "dosisOVia", etiqueta: "Dosis o vía (opcional)", tipo: "text", opcional: true, placeholder: "Ej.: 0,5 ml / subcutánea" },
                { nombre: "monto", etiqueta: "Monto / Costo ($)", tipo: "number", min: "0", paso: "0.01", valorPorDefecto: "0", ayuda: "Si no tuvo costo, dejá 0." },
                { nombre: "proximaFecha", etiqueta: "Próximo refuerzo (opcional)", tipo: "date", opcional: true },
                { nombre: "observaciones", etiqueta: "Observaciones (opcionales)", tipo: "text", opcional: true }
            ],
            columnas: [
                crearColumna("idVacunacion", "ID"),
                crearColumna("nroLote", "Lote"),
                crearColumna("fechaVacunacion", "Fecha"),
                crearColumna("tipoVacuna", "Vacuna"),
                crearColumna("dosisOVia", "Dosis / vía"),
                crearColumna("monto", "Monto / Costo"),
                crearColumna("proximaFecha", "Próximo refuerzo"),
                crearColumna("observaciones", "Observaciones")
            ]
        },
        comprasAlimento: {
            titulo: "Compras de alimento",
            descripcion: "Controlá las compras de bolsas, proveedores y precios del alimento.",
            ruta: "/api/compras-alimento",
            campos: [
                { nombre: "fechaCompra", etiqueta: "Fecha de compra", tipo: "date", requerido: true, max: fechaHoy(), valorPorDefecto: fechaHoy() },
                { nombre: "tipoAlimento", etiqueta: "Tipo de alimento", tipo: "text", requerido: true, placeholder: "Ej.: Iniciador, Ponedoras" },
                { nombre: "cantidadBolsas", etiqueta: "Cantidad de bolsas", tipo: "number", requerido: true, min: "1", paso: "1" },
                { nombre: "precioPorBolsa", etiqueta: "Precio por bolsa", tipo: "number", requerido: true, min: "0", paso: "0.01" },
                { nombre: "proveedor", etiqueta: "Proveedor (opcional)", tipo: "text", opcional: true }
            ],
            columnas: [
                crearColumna("idCompra", "ID"),
                crearColumna("fechaCompra", "Fecha"),
                crearColumna("tipoAlimento", "Alimento"),
                crearColumna("cantidadBolsas", "Bolsas"),
                crearColumna("precioPorBolsa", "Precio / bolsa"),
                crearColumna("proveedor", "Proveedor")
            ]
        },
        pedidos: {
            titulo: "Pedidos",
            descripcion: "Gestioná los pedidos de maples y actualizá su estado de entrega y venta.",
            ruta: "/api/pedidos",
            campos: [
                { nombre: "fechaPedido", etiqueta: "Fecha del pedido", tipo: "date", requerido: true, max: fechaHoy(), valorPorDefecto: fechaHoy() },
                { nombre: "cantidadMaples", etiqueta: "Cantidad de maples", tipo: "number", requerido: true, min: "0.01", paso: "0.01" },
                { nombre: "tipoMaplePedido", etiqueta: "Tipo de maple", tipo: "select", requerido: true, opciones: TIPOS_MAPLE },
                { nombre: "precioPorMaple", etiqueta: "Precio por maple", tipo: "number", requerido: true, min: "0", paso: "0.01" },
                { nombre: "cliente", etiqueta: "Cliente (opcional)", tipo: "text", opcional: true },
                { nombre: "estado", etiqueta: "Estado", tipo: "select", requerido: true, opciones: ESTADOS_PEDIDO, valorPorDefecto: "PENDIENTE" }
            ],
            columnas: [
                crearColumna("idPedido", "ID"),
                crearColumna("fechaPedido", "Fecha"),
                crearColumna("cliente", "Cliente"),
                crearColumna("tipoMaplePedido", "Tipo de maple"),
                crearColumna("cantidadMaples", "Maples"),
                crearColumna("precioPorMaple", "Precio / maple"),
                crearColumna("estado", "Estado", "estadoPedido")
            ],
            conAcciones: true
        },
        gastos: {
            titulo: "Gastos generales",
            descripcion: "Registrá los costos operativos que no corresponden a alimento.",
            ruta: "/api/gastos",
            campos: [
                { nombre: "fechaGasto", etiqueta: "Fecha del gasto", tipo: "date", requerido: true, max: fechaHoy(), valorPorDefecto: fechaHoy() },
                { nombre: "descripcion", etiqueta: "Descripción", tipo: "text", requerido: true, placeholder: "Ej.: Energía eléctrica" },
                { nombre: "monto", etiqueta: "Monto", tipo: "number", requerido: true, min: "0.01", paso: "0.01" }
            ],
            columnas: [
                crearColumna("idGasto", "ID"),
                crearColumna("fechaGasto", "Fecha"),
                crearColumna("descripcion", "Descripción"),
                crearColumna("monto", "Monto")
            ]
        }
    };

    const SECCIONES = [
        {
            titulo: "Gallinero y Producción",
            tarjetas: [
                { clave: "lotes", numero: "01", titulo: "Lotes", descripcion: "Camadas, razas y población activa de cada grupo." },
                { clave: "produccion", numero: "02", titulo: "Producción diaria", descripcion: "Huevos recolectados y clasificación por tamaño." },
                { clave: "bajas", numero: "03", titulo: "Bajas de gallinas", descripcion: "Bajas registradas y descuento automático de población." },
                { clave: "vacunaciones", numero: "04", titulo: "Vacunaciones", descripcion: "Vacunas aplicadas, dosis y próximos refuerzos." },
                { clave: "comprasAlimento", numero: "05", titulo: "Compras de alimento", descripcion: "Bolsas compradas, proveedores y precios." }
            ]
        },
        {
            titulo: "Pedidos y Finanzas",
            tarjetas: [
                { clave: "pedidos", numero: "06", titulo: "Pedidos", descripcion: "Seguimiento de pedidos y ventas de maples." },                
                { clave: "gastos", numero: "07", titulo: "Gastos generales", descripcion: "Otros costos operativos del gallinero." },
                { clave: "reportes", numero: "08", titulo: "Balance y Reportes", descripcion: "Las 7 vistas de ingresos, producción y balance." }
            ]
        }
    ];

    const REPORTES = [
        {
            titulo: "Ingresos mensuales",
            descripcion: "Ventas concretadas y maples vendidos por mes.",
            ruta: "/api/reportes/ingresos-mensuales",
            columnas: [
                columnaPeriodo(),
                crearColumna("cantidadPedidos", "Pedidos"),
                crearColumna("totalIngresos", "Ingresos"),
                crearColumna("totalMaples", "Maples")
            ]
        },
        {
            titulo: "Egresos de alimento",
            descripcion: "Compras de alimento y monto invertido por mes.",
            ruta: "/api/reportes/egresos-alimento",
            columnas: [
                columnaPeriodo(),
                crearColumna("cantidadCompras", "Compras"),
                crearColumna("sumaBolsas", "Bolsas"),
                crearColumna("precioAlimentos", "Total")
            ]
        },
        {
            titulo: "Gastos generales",
            descripcion: "Cantidad y total de gastos generales por mes.",
            ruta: "/api/reportes/gastos-generales",
            columnas: [
                columnaPeriodo(),
                crearColumna("cantidadRegistros", "Registros"),
                crearColumna("totalGastado", "Total gastado")
            ]
        },
        {
            titulo: "Ventas por tipo de maple",
            descripcion: "Pedidos vendidos, maples e ingresos según el tipo.",
            ruta: "/api/reportes/ventas-por-maple",
            columnas: [
                crearColumna("tipoMaplePedido", "Tipo de maple"),
                crearColumna("cantidadPedidos", "Pedidos"),
                crearColumna("totalMaples", "Maples"),
                crearColumna("ingresoTotal", "Ingreso total")
            ]
        },
        {
            titulo: "Resumen productivo por lote",
            descripcion: "Huevos, maples y promedio de producción por lote.",
            ruta: "/api/reportes/resumen-productivo-lotes",
            columnas: [
                crearColumna("nroLote", "Lote"),
                crearColumna("fechaNacimiento", "Nacimiento"),
                crearColumna("raza", "Raza"),
                crearColumna("cantidadGallinasInicial", "Iniciales"),
                crearColumna("cantGallinasActual", "Actuales"),
                crearColumna("cantRegistrados", "Registros"),
                crearColumna("cantHuvos", "Huevos"),
                crearColumna("cantMaples", "Maples"),
                crearColumna("promedioHuevos", "Promedio huevos")
            ]
        },
        {
            titulo: "Estado sanitario de lotes",
            descripcion: "Población y total de bajas acumuladas por lote.",
            ruta: "/api/reportes/estado-sanitario-lotes",
            columnas: [
                crearColumna("nroLote", "Lote"),
                crearColumna("cantidadGallinasInicial", "Iniciales"),
                crearColumna("cantGallinasActual", "Actuales"),
                crearColumna("eventosBaja", "Eventos de baja"),
                crearColumna("totalBajas", "Total bajas")
            ]
        },
        {
            titulo: "Balance mensual",
            descripcion: "Ingresos menos alimento, gastos generales y vacunación por mes.",
            ruta: "/api/reportes/balance-mensual",
            columnas: [
                columnaPeriodo(),
                crearColumna("totalIngresos", "Ingresos"),
                crearColumna("totalAlimento", "Alimento"),
                crearColumna("totalGastosGenerales", "Gastos generales"),
                crearColumna("totalVacunacion", "Vacunación"),
                crearColumna("balanceNeto", "Balance neto")
            ]
        }
    ];

    const KPIS_FINANCIEROS = [
        { clave: "totalIngresosVentas", etiqueta: "Ingresos por ventas" },
        { clave: "totalEgresosAlimento", etiqueta: "Egresos de alimento", detalle: "totalKilogramosAlimento" },
        { clave: "totalGastosGenerales", etiqueta: "Gastos generales" },
        { clave: "totalEgresosVacunacion", etiqueta: "Egresos de vacunación" },
        { clave: "totalEgresos", etiqueta: "Egresos totales", destacado: true },
        { clave: "balanceNeto", etiqueta: "Balance neto", signoNegativo: true }
    ];

    function formatearFecha(valor) {
        if (typeof valor !== "string" || !/^\d{4}-\d{2}-\d{2}$/.test(valor)) {
            return valor;
        }
        const partes = valor.split("-");
        return partes[2] + "/" + partes[1] + "/" + partes[0];
    }

    function formatearMonto(valor) {
        if (valor === null || valor === undefined || valor === "") {
            return "—";
        }
        const numero = Number(valor);
        if (!Number.isFinite(numero)) {
            return String(valor);
        }
        return new Intl.NumberFormat("es-AR", {
            minimumFractionDigits: 2,
            maximumFractionDigits: 2
        }).format(numero);
    }

    function formatearValor(clave, valor) {
        if (valor === null || valor === undefined || valor === "") {
            return "—";
        }
        if (typeof valor === "boolean") {
            return valor ? "Sí" : "No";
        }
        if (typeof valor === "number" && DECIMALES.has(clave)) {
            return formatearMonto(valor);
        }
        if (clave === "fechaNacimiento" || clave === "fechaProduccion" || clave === "fechaBaja"
                || clave === "fechaVacunacion" || clave === "proximaFecha"
                || clave === "fechaCompra" || clave === "fechaPedido" || clave === "fechaGasto") {
            return formatearFecha(valor);
        }
        if (clave === "tipoMaplePedido") {
            return ETIQUETAS_TIPO_MAPLE[valor] || valor;
        }
        return valor;
    }

    function formatearHuevosYMaples(cantidad) {
        if (cantidad === null || cantidad === undefined || cantidad === "") {
            return "—";
        }
        const numero = Number(cantidad);
        if (!Number.isFinite(numero)) {
            return String(cantidad);
        }
        return cantidad + " huevos · " + (numero / 30).toFixed(2) + " maples";
    }

    function crearTabla(columnas, filas, conAcciones, accionesPorFila, mensajeVacio) {
        const contenedor = crearElemento("div", { clase: "tabla-contenedor" });
        const tabla = crearElemento("table");
        const filaCabecera = crearElemento("tr");

        columnas.forEach(function (columna) {
            filaCabecera.appendChild(crearElemento("th", { texto: columna.etiqueta }));
        });
        if (conAcciones) {
            filaCabecera.appendChild(crearElemento("th", { texto: "Acción" }));
        }
        tabla.appendChild(crearElemento("thead", {}, filaCabecera));

        const cuerpo = crearElemento("tbody");
        if (!filas || filas.length === 0) {
            const celda = crearElemento("td", {
                colspan: String(columnas.length + (conAcciones ? 1 : 0)),
                clase: "celda-vacia",
                texto: mensajeVacio || "Todavía no hay registros para mostrar."
            });
            cuerpo.appendChild(crearElemento("tr", {}, celda));
        } else {
            filas.forEach(function (fila) {
                const filaTabla = crearElemento("tr");
                columnas.forEach(function (columna) {
                    const celda = crearElemento("td");
                    const valor = columna.obtener ? columna.obtener(fila) : fila[columna.clave];
                    if (columna.tipo === "estadoPedido") {
                        const estado = fila.estado || "PENDIENTE";
                        const estilo = ESTILOS_ESTADO_PEDIDO[estado] || "pendiente";
                        const etiqueta = ETIQUETAS_ESTADO_PEDIDO[estado] || estado;
                        celda.appendChild(crearElemento("span", {
                            clase: "badge " + estilo,
                            texto: etiqueta
                        }));
                    } else {
                        celda.textContent = formatearValor(columna.clave, valor);
                        if (columna.clave === "balanceNeto" && Number(valor) < 0) {
                            celda.className = "valor-negativo";
                        }
                    }
                    filaTabla.appendChild(celda);
                });
                if (conAcciones) {
                    filaTabla.appendChild(accionesPorFila(fila));
                }
                cuerpo.appendChild(filaTabla);
            });
        }

        tabla.appendChild(cuerpo);
        contenedor.appendChild(tabla);
        return contenedor;
    }

    function mostrarMensajeModulo(texto, tipo) {
        const contenedor = document.getElementById("mensajeModulo");
        if (!contenedor) {
            return;
        }
        contenedor.textContent = texto;
        contenedor.className = "mensaje " + tipo;
        contenedor.hidden = false;
    }

    function limpiarMensajeModulo() {
        const contenedor = document.getElementById("mensajeModulo");
        if (contenedor) {
            contenedor.hidden = true;
            contenedor.textContent = "";
        }
    }

    function limpiarContenido() {
        destruirGraficoPostura();
        const contenido = document.getElementById("contenido");
        while (contenido.firstChild) {
            contenido.removeChild(contenido.firstChild);
        }
    }

    function crearBotonVolver() {
        const boton = crearElemento("button", {
            type: "button",
            clase: "boton volver",
            texto: "← Volver al inicio"
        });
        boton.addEventListener("click", function () {
            navegar("#inicio");
        });
        return boton;
    }

    function mostrarVistaApp() {
        document.getElementById("vistaLogin").hidden = true;
        document.getElementById("vistaApp").hidden = false;
        const usuario = global.Auth.obtenerUsuario();
        document.getElementById("nombreUsuario").textContent = usuario
            ? (usuario.nombre || usuario.email || "")
            : "";
    }

    function mostrarLogin(mensaje) {
        if (mensaje) {
            mensajeSesionPendiente = mensaje;
        }
        if (global.location.hash !== "#login") {
            global.location.hash = "#login";
            return;
        }
        document.getElementById("vistaApp").hidden = true;
        document.getElementById("vistaLogin").hidden = false;
        global.Auth.prepararLogin();
        if (mensajeSesionPendiente) {
            global.Auth.mostrarMensaje(mensajeSesionPendiente, "error");
            mensajeSesionPendiente = "";
        }
    }

    function renderInicio() {
        mostrarVistaApp();
        limpiarContenido();
        const contenido = document.getElementById("contenido");
        const usuario = global.Auth.obtenerUsuario();
        const saludo = usuario && usuario.nombre ? "Hola, " + usuario.nombre : "Bienvenido";

        contenido.appendChild(crearElemento("section", { clase: "encabezado-inicio" }, [
            crearElemento("h1", { texto: saludo }),
            crearElemento("p", { texto: "Elegí un módulo para registrar y consultar la información del gallinero." })
        ]));

        SECCIONES.forEach(function (seccion) {
            const grilla = crearElemento("div", { clase: "grilla-tarjetas" });
            seccion.tarjetas.forEach(function (tarjeta) {
                const boton = crearElemento("button", {
                    type: "button",
                    clase: "tarjeta-modulo" + (tarjeta.destacada ? " destacada" : "")
                }, [
                    crearElemento("span", { clase: "tarjeta-numero", texto: tarjeta.numero }),
                    crearElemento("h3", { texto: tarjeta.titulo }),
                    crearElemento("p", { texto: tarjeta.descripcion })
                ]);
                if (tarjeta.etiqueta) {
                    boton.appendChild(crearElemento("span", {
                        clase: "tarjeta-etiqueta",
                        texto: tarjeta.etiqueta
                    }));
                }
                boton.addEventListener("click", function () {
                    navegar("#" + tarjeta.clave);
                });
                grilla.appendChild(boton);
            });
            contenido.appendChild(crearElemento("section", { clase: "seccion-inicio" }, [
                crearElemento("div", { clase: "seccion-titulo" }, crearElemento("h2", { texto: seccion.titulo })),
                grilla
            ]));
        });
    }

    function obtenerCantidadHuevos(control) {
        if (!control) {
            return 0;
        }
        const valor = String(control.value || "").trim();
        if (!valor) {
            return 0;
        }
        const numero = Number(valor);
        if (!Number.isFinite(numero) || numero < 0) {
            return 0;
        }
        return Math.trunc(numero);
    }

    function actualizarCalculoProduccion(formulario) {
        const nombres = [
            "huevosJumbo", "huevosExtra", "huevosGrande",
            "huevosMediano", "huevosMedianito", "huevosPrepostura"
        ];
        let totalHuevos = 0;
        nombres.forEach(function (nombre) {
            const cantidad = obtenerCantidadHuevos(formulario.elements[nombre]);
            totalHuevos += cantidad;
            const ayuda = formulario.querySelector('[data-maples-huevos="' + nombre + '"]');
            if (ayuda) {
                ayuda.textContent = (cantidad / 30).toFixed(2) + " maples";
            }
        });
        const total = formulario.elements["cantidadHuevos"];
        const maples = formulario.elements["cantidadMaples"];
        if (total) {
            total.value = String(totalHuevos);
        }
        if (maples) {
            maples.value = (totalHuevos / 30).toFixed(2);
        }
    }

    function crearCampo(campo) {
        const id = "campo-" + campo.nombre;
        if (campo.tipo === "checkbox") {
            return crearElemento("label", { clase: "campo-checkbox" }, [
                crearElemento("input", { type: "checkbox", name: campo.nombre, id: id }),
                crearElemento("span", { texto: campo.etiqueta })
            ]);
        }

        const contenedor = crearElemento("div", {
            clase: campo.soloLectura === true ? "campo campo-calculado" : "campo"
        });
        contenedor.appendChild(crearElemento("label", { for: id, texto: campo.etiqueta }));

        let control;
        if (campo.tipo === "select") {
            control = crearElemento("select", {
                name: campo.nombre,
                id: id,
                required: campo.requerido
            });
            control.appendChild(crearElemento("option", { value: "", texto: "Seleccioná una opción" }));
            campo.opciones.forEach(function (opcion) {
                control.appendChild(crearElemento("option", {
                    value: opcion.valor,
                    texto: opcion.etiqueta,
                    selected: opcion.valor === campo.valorPorDefecto
                }));
            });
        } else {
            control = crearElemento("input", {
                type: campo.tipo,
                name: campo.nombre,
                id: id,
                required: campo.requerido,
                min: campo.min,
                max: campo.max,
                step: campo.paso,
                placeholder: campo.placeholder,
                value: campo.valorPorDefecto,
                readonly: campo.soloLectura === true,
                tabindex: campo.soloLectura === true ? "-1" : null
            });
        }
        contenedor.appendChild(control);
        if (campo.maplesHuevos === true) {
            contenedor.appendChild(crearElemento("small", {
                clase: "campo-ayuda",
                "data-maples-huevos": campo.nombre,
                texto: "0.00 maples"
            }));
        }
        if (campo.ayuda) {
            contenedor.appendChild(crearElemento("small", { clase: "campo-ayuda", texto: campo.ayuda }));
        }
        return contenedor;
    }

    function construirFormulario(modulo, clave) {
        const formulario = crearElemento("form", { clase: "formulario-datos" });
        const grilla = crearElemento("div", { clase: "grilla-campos" });
        modulo.campos.forEach(function (campo) {
            grilla.appendChild(crearCampo(campo));
        });
        formulario.appendChild(grilla);

        if (modulo.ayuda) {
            formulario.appendChild(crearElemento("p", {
                clase: "ayuda-formulario",
                texto: modulo.ayuda
            }));
        }

        const pie = crearElemento("div", { clase: "formulario-pie" });
        pie.appendChild(crearElemento("button", {
            type: "submit",
            clase: "boton primario",
            texto: "Guardar registro"
        }));
        formulario.appendChild(pie);

        if (typeof modulo.calcular === "function") {
            formulario.addEventListener("input", function () {
                modulo.calcular(formulario);
            });
            modulo.calcular(formulario);
        }

        formulario.addEventListener("submit", function (evento) {
            evento.preventDefault();
            enviarFormulario(modulo, clave, formulario, pie.firstChild);
        });
        return formulario;
    }

    function obtenerCuerpo(formulario, campos) {
        const cuerpo = {};
        campos.forEach(function (campo) {
            if (campo.soloLectura === true) {
                return;
            }
            const control = formulario.elements[campo.nombre];
            if (campo.tipo === "checkbox") {
                cuerpo[campo.nombre] = Boolean(control.checked);
                return;
            }
            const valor = String(control.value || "").trim();
            if (!valor) {
                if (campo.opcional) {
                    return;
                }
                if (campo.valorPorDefecto !== undefined) {
                    cuerpo[campo.nombre] = campo.tipo === "number" ? Number(campo.valorPorDefecto) : campo.valorPorDefecto;
                }
                return;
            }
            cuerpo[campo.nombre] = campo.tipo === "number" ? Number(valor) : valor;
        });
        return cuerpo;
    }

    async function enviarFormulario(modulo, clave, formulario, boton) {
        limpiarMensajeModulo();
        boton.disabled = true;
        try {
            await global.API.post(modulo.ruta, obtenerCuerpo(formulario, modulo.campos));
            formulario.reset();
            if (typeof modulo.calcular === "function") {
                modulo.calcular(formulario);
            }
            mostrarMensajeModulo("Registro guardado correctamente.", "exito");
            await cargarDatosModulo(clave);
        } catch (error) {
            mostrarMensajeModulo(error.message, "error");
        } finally {
            boton.disabled = false;
        }
    }

    function crearAccionPedido(pedido) {
        const celda = crearElemento("td");
        if (pedido.estado === "VENDIDO") {
            celda.appendChild(crearElemento("span", {
                clase: "badge vendido",
                texto: "Completado"
            }));
            return celda;
        }
        let textoBoton = "Marcar como entregado";
        let estadoSiguiente = "ENTREGADO";
        let mensaje = "Pedido #" + pedido.idPedido + " marcado como entregado.";
        if (pedido.estado === "ENTREGADO") {
            textoBoton = "Marcar como vendido";
            estadoSiguiente = "VENDIDO";
            mensaje = "Pedido #" + pedido.idPedido + " marcado como vendido.";
        }
        const boton = crearElemento("button", {
            type: "button",
            clase: "boton pequeño exito",
            texto: textoBoton
        });
        boton.addEventListener("click", async function () {
            boton.disabled = true;
            try {
                await global.API.patch("/api/pedidos/" + encodeURIComponent(pedido.idPedido), {
                    estado: estadoSiguiente
                });
                mostrarMensajeModulo(mensaje, "exito");
                await cargarDatosModulo("pedidos");
            } catch (error) {
                mostrarMensajeModulo(error.message, "error");
                boton.disabled = false;
            }
        });
        celda.appendChild(boton);
        return celda;
    }

    function cargarDatosModulo(clave) {
        const modulo = MODULOS[clave];
        const contenedor = document.getElementById("tablaContenedor");
        if (!modulo || !contenedor) {
            return Promise.resolve();
        }
        contenedor.textContent = "";
        contenedor.appendChild(crearElemento("p", {
            clase: "estado-carga",
            texto: "Cargando registros…"
        }));
        return global.API.get(modulo.ruta).then(function (filas) {
            const destino = document.getElementById("tablaContenedor");
            if (!destino) {
                return;
            }
            destino.textContent = "";
            destino.appendChild(crearTabla(
                modulo.columnas,
                filas,
                modulo.conAcciones === true,
                crearAccionPedido,
                "Todavía no hay registros cargados."
            ));
        }).catch(function (error) {
            const destino = document.getElementById("tablaContenedor");
            if (!destino) {
                return;
            }
            destino.textContent = "";
            destino.appendChild(crearElemento("p", {
                clase: "estado-carga",
                texto: "No se pudieron cargar los registros."
            }));
            mostrarMensajeModulo(error.message, "error");
        });
    }

    function renderModulo(clave) {
        const modulo = MODULOS[clave];
        if (!modulo) {
            renderInicio();
            return;
        }
        mostrarVistaApp();
        limpiarContenido();
        const contenido = document.getElementById("contenido");
        contenido.appendChild(crearBotonVolver());
        contenido.appendChild(crearElemento("section", { clase: "encabezado-modulo" }, [
            crearElemento("div", {}, [
                crearElemento("h1", { texto: modulo.titulo }),
                crearElemento("p", { texto: modulo.descripcion })
            ])
        ]));
        contenido.appendChild(crearElemento("div", {
            id: "mensajeModulo",
            clase: "mensaje",
            role: "status",
            "aria-live": "polite",
            hidden: true
        }));

        contenido.appendChild(crearElemento("section", { clase: "tarjeta" }, [
            crearElemento("h2", { texto: "Registrar nuevo" }),
            construirFormulario(modulo, clave)
        ]));

        const cabecera = crearElemento("div", { clase: "tarjeta-cabecera" },
            crearElemento("h2", { texto: "Registros existentes" }));
        const botonActualizar = crearElemento("button", {
            type: "button",
            clase: "boton secundario pequeño",
            texto: "Actualizar"
        });
        botonActualizar.addEventListener("click", function () {
            limpiarMensajeModulo();
            cargarDatosModulo(clave);
        });
        cabecera.appendChild(botonActualizar);

        contenido.appendChild(crearElemento("section", { clase: "tarjeta" }, [
            cabecera,
            crearElemento("div", { id: "tablaContenedor" })
        ]));

        cargarDatosModulo(clave);
    }

    function cargarReportes(contenedores) {
        REPORTES.forEach(function (reporte, indice) {
            const destino = contenedores[indice];
            destino.textContent = "";
            destino.appendChild(crearElemento("p", {
                clase: "estado-carga",
                texto: "Cargando reporte…"
            }));
            global.API.get(reporte.ruta).then(function (filas) {
                if (!destino.isConnected) {
                    return;
                }
                destino.textContent = "";
                destino.appendChild(crearTabla(
                    reporte.columnas,
                    filas,
                    false,
                    null,
                    "Sin datos para este reporte."
                ));
            }).catch(function (error) {
                if (!destino.isConnected) {
                    return;
                }
                destino.textContent = "";
                destino.appendChild(crearElemento("p", {
                    clase: "mensaje error",
                    texto: error.message
                }));
            });
        });
    }

    function formatearPorcentaje(valor) {
        if (valor === null || valor === undefined || valor === "") {
            return "—";
        }
        return new Intl.NumberFormat("es-AR", {
            minimumFractionDigits: 1,
            maximumFractionDigits: 2
        }).format(valor) + " %";
    }

    function textoEstadoPostura(estado) {
        if (estado === "OPTIMO") {
            return "Excelente";
        }
        if (estado === "ALERTA") {
            return "Dentro de lo esperado";
        }
        if (estado === "CRITICO") {
            return "Por debajo de la curva";
        }
        if (estado === "SIN_POSTURA_ESPERADA") {
            return "Sin postura esperada";
        }
        if (estado === "SIN_GALLINAS_ACTIVAS") {
            return "Sin gallinas activas";
        }
        return "Sin datos reales";
    }

    function textoDiferenciaPostura(diferencia) {
        if (diferencia === null || diferencia === undefined) {
            return "Sin datos reales para comparar";
        }
        const valor = new Intl.NumberFormat("es-AR", {
            minimumFractionDigits: 1,
            maximumFractionDigits: 2,
            signDisplay: "always"
        }).format(diferencia);
        if (diferencia >= 0) {
            return valor + "% sobre lo ideal";
        }
        return valor + "% bajo lo ideal";
    }

    function etiquetaPuntoPostura(punto) {
        if (punto.fechaProduccion) {
            return formatearFecha(punto.fechaProduccion);
        }
        return "Semana " + punto.semanaVida;
    }

    function destruirGraficoPostura() {
        if (graficoPosturaActivo) {
            graficoPosturaActivo.destroy();
            graficoPosturaActivo = null;
        }
    }

    function actualizarMensajeCurva(estado, texto, tipo) {
        estado.mensaje.textContent = texto;
        estado.mensaje.className = "mensaje-curva " + tipo;
        estado.mensaje.hidden = false;
    }

    function ocultarMensajeCurva(estado) {
        estado.mensaje.hidden = true;
        estado.mensaje.textContent = "";
    }

    function renderizarGraficoPostura(estado, puntos) {
        destruirGraficoPostura();
        const etiquetas = [];
        const datosReales = [];
        const datosIdeales = [];
        let tieneRegistros = false;
        let tieneReales = false;

        puntos.forEach(function (punto) {
            etiquetas.push(etiquetaPuntoPostura(punto));
            if (punto.fechaProduccion) {
                tieneRegistros = true;
            }
            if (punto.posturaReal === null || punto.posturaReal === undefined) {
                datosReales.push(null);
            } else {
                datosReales.push(punto.posturaReal);
                tieneReales = true;
            }
            datosIdeales.push(POSTURA_IDEAL);
        });

        estado.puntos = puntos;
        estado.tieneReales = tieneReales;

        if (!tieneRegistros) {
            actualizarMensajeCurva(estado, "Todavía no hay registros de producción para este lote. Se muestra la curva ideal de referencia.", "aviso");
        } else if (!tieneReales) {
            actualizarMensajeCurva(estado, "El lote no tiene gallinas activas (cantidad actual = 0), por lo que no se puede calcular el porcentaje de postura real. Se muestra la curva ideal de referencia.", "aviso");
        } else {
            ocultarMensajeCurva(estado);
        }

        if (typeof global.Chart === "undefined") {
            actualizarMensajeCurva(estado, "No se pudo cargar el gráfico (Chart.js no disponible).", "error");
            return;
        }

        graficoPosturaActivo = new global.Chart(estado.canvas.getContext("2d"), {
            type: "line",
            data: {
                labels: etiquetas,
                datasets: [
                    {
                        label: "Postura real",
                        data: datosReales,
                        borderColor: "#2f6b3f",
                        backgroundColor: "rgba(47, 107, 63, 0.12)",
                        pointBackgroundColor: "#2f6b3f",
                        pointRadius: 3,
                        pointHoverRadius: 5,
                        tension: 0.25,
                        spanGaps: true
                    },
                    {
                        label: "Ideal (92%)",
                        data: datosIdeales,
                        borderColor: "#6b7f8f",
                        backgroundColor: "rgba(107, 127, 143, 0.08)",
                        borderDash: [6, 4],
                        pointBackgroundColor: "#6b7f8f",
                        pointRadius: 2,
                        pointHoverRadius: 4,
                        tension: 0.25
                    }
                ]
            },
            options: {
                responsive: true,
                maintainAspectRatio: false,
                interaction: {
                    mode: "index",
                    intersect: false
                },
                plugins: {
                    legend: {
                        display: true,
                        labels: {
                            usePointStyle: true,
                            boxWidth: 10
                        }
                    },
                    tooltip: {
                        callbacks: {
                            title: function (items) {
                                if (!items || items.length === 0) {
                                    return "";
                                }
                                const punto = estado.puntos[items[0].dataIndex];
                                if (!punto) {
                                    return "";
                                }
                                let titulo = etiquetaPuntoPostura(punto);
                                if (punto.fechaProduccion) {
                                    titulo = titulo + " (semana " + punto.semanaVida + ")";
                                }
                                return titulo;
                            },
                            label: function (item) {
                                if (item.dataset.label === "Postura real") {
                                    if (item.raw === null || item.raw === undefined) {
                                        return "Postura real: sin datos";
                                    }
                                    return "Postura real: " + formatearPorcentaje(item.raw);
                                }
                                return "Ideal (92%): " + formatearPorcentaje(item.raw);
                            },
                            afterBody: function (items) {
                                if (!items || items.length === 0) {
                                    return [];
                                }
                                const punto = estado.puntos[items[0].dataIndex];
                                if (!punto) {
                                    return [];
                                }
                                if (punto.posturaReal === null || punto.posturaReal === undefined) {
                                    if (punto.fechaProduccion) {
                                        return ["Sin gallinas activas: no se puede calcular la postura real"];
                                    }
                                    return ["Sin registros reales para este punto"];
                                }
                                return [
                                    "Diferencia: " + textoDiferenciaPostura(punto.diferencia),
                                    "Estado: " + textoEstadoPostura(punto.estado)
                                ];
                            }
                        }
                    }
                },
                scales: {
                    x: {
                        title: {
                            display: true,
                            text: tieneRegistros ? "Fecha de producción" : "Semanas de vida"
                        }
                    },
                    y: {
                        beginAtZero: true,
                        suggestedMax: 100,
                        title: {
                            display: true,
                            text: "Porcentaje de postura (%)"
                        },
                        ticks: {
                            callback: function (value) {
                                return value + "%";
                            }
                        }
                    }
                }
            }
        });
    }

    function cargarCurvaPostura(estado, nroLote) {
        estado.contenedorGrafico.classList.add("cargando");
        global.API.get("/api/produccion/curva-postura/" + encodeURIComponent(nroLote)).then(function (puntos) {
            if (!estado.selector.isConnected) {
                return;
            }
            estado.contenedorGrafico.classList.remove("cargando");
            renderizarGraficoPostura(estado, puntos || []);
        }).catch(function (error) {
            if (!estado.selector.isConnected) {
                return;
            }
            estado.contenedorGrafico.classList.remove("cargando");
            destruirGraficoPostura();
            actualizarMensajeCurva(estado, error.message, "error");
        });
    }

    function construirTarjetaResumenFinanciero() {
        const tarjeta = crearElemento("section", { clase: "tarjeta tarjeta-kpis" });
        const cabecera = crearElemento("div", { clase: "tarjeta-cabecera curva-cabecera" });
        cabecera.appendChild(crearElemento("div", {}, [
            crearElemento("h2", { texto: "Resumen financiero" }),
            crearElemento("p", {
                clase: "reporte-descripcion",
                texto: "Totales acumulados de ingresos, egresos y balance neto."
            })
        ]));

        const desde = crearElemento("input", { type: "date", id: "kpiDesde", "aria-label": "Desde" });
        const hasta = crearElemento("input", { type: "date", id: "kpiHasta", "aria-label": "Hasta" });
        const botonAplicar = crearElemento("button", {
            type: "button",
            clase: "boton secundario pequeño",
            texto: "Aplicar período"
        });
        const botonTodos = crearElemento("button", {
            type: "button",
            clase: "boton secundario pequeño",
            texto: "Todo el histórico"
        });
        const filtro = crearElemento("div", { clase: "filtro-periodo" }, [
            crearElemento("label", { clase: "selector-lote" }, [crearElemento("span", { texto: "Desde" }), desde]),
            crearElemento("label", { clase: "selector-lote" }, [crearElemento("span", { texto: "Hasta" }), hasta]),
            botonAplicar,
            botonTodos
        ]);
        cabecera.appendChild(filtro);
        tarjeta.appendChild(cabecera);

        const mensaje = crearElemento("p", { clase: "mensaje-curva", hidden: true });
        const grilla = crearElemento("div", { clase: "grilla-kpis" });
        const valores = {};

        KPIS_FINANCIEROS.forEach(function (kpi) {
            const valorNodo = crearElemento("strong", { clase: "kpi-valor", texto: "Cargando…" });
            valores[kpi.clave] = valorNodo;
            const tarjetaKpi = crearElemento("div", {
                clase: "tarjeta-kpi" + (kpi.destacado ? " destacada" : "")
            }, [
                crearElemento("span", { clase: "kpi-etiqueta", texto: kpi.etiqueta }),
                valorNodo
            ]);
            if (kpi.detalle) {
                tarjetaKpi.appendChild(crearElemento("span", { clase: "kpi-detalle" }));
            }
            grilla.appendChild(tarjetaKpi);
        });

        tarjeta.appendChild(mensaje);
        tarjeta.appendChild(grilla);

        const estado = {
            tarjeta: tarjeta,
            mensaje: mensaje,
            grilla: grilla,
            desde: desde,
            hasta: hasta
        };

        function cargar(desdeValor, hastaValor) {
            let ruta = "/api/finanzas/resumen";
            if (desdeValor && hastaValor) {
                ruta = ruta + "?desde=" + encodeURIComponent(desdeValor)
                    + "&hasta=" + encodeURIComponent(hastaValor);
            }
            ocultarMensajeCurva(estado);
            grilla.classList.add("cargando");
            global.API.get(ruta).then(function (resumen) {
                if (!tarjeta.isConnected) {
                    return;
                }
                grilla.classList.remove("cargando");
                if (!resumen) {
                    return;
                }
                KPIS_FINANCIEROS.forEach(function (kpi) {
                    const nodo = valores[kpi.clave];
                    nodo.textContent = "$ " + formatearMonto(resumen[kpi.clave]);
                    if (kpi.signoNegativo && Number(resumen[kpi.clave]) < 0) {
                        nodo.classList.add("valor-negativo");
                    } else {
                        nodo.classList.remove("valor-negativo");
                    }
                    if (kpi.detalle) {
                        const detalle = nodo.parentNode.querySelector(".kpi-detalle");
                        detalle.textContent = resumen[kpi.detalle] + " kg de alimento";
                    }
                });
            }).catch(function (error) {
                if (!tarjeta.isConnected) {
                    return;
                }
                grilla.classList.remove("cargando");
                actualizarMensajeCurva(estado, error.message, "error");
            });
        }

        botonAplicar.addEventListener("click", function () {
            if (!desde.value || !hasta.value) {
                actualizarMensajeCurva(estado, "Completá las dos fechas del período o usá «Todo el histórico».", "error");
                return;
            }
            cargar(desde.value, hasta.value);
        });
        botonTodos.addEventListener("click", function () {
            desde.value = "";
            hasta.value = "";
            cargar();
        });

        estado.cargar = cargar;
        cargar();
        return estado;
    }

    function construirTarjetaCurvaPostura() {
        const tarjeta = crearElemento("section", { clase: "tarjeta tarjeta-curva" });
        const cabecera = crearElemento("div", { clase: "tarjeta-cabecera curva-cabecera" });
        const titulo = crearElemento("div", {}, [
            crearElemento("h2", { texto: "Curva de postura por lote" }),
            crearElemento("p", {
                clase: "reporte-descripcion",
                texto: "Compará la postura real del lote contra la referencia ideal fija de 92%."
            })
        ]);
        cabecera.appendChild(titulo);

        const selectorGrupo = crearElemento("label", { clase: "selector-lote" });
        selectorGrupo.appendChild(crearElemento("span", { texto: "Lote" }));
        const selector = crearElemento("select", { id: "selectorLoteCurva" });
        selectorGrupo.appendChild(selector);
        cabecera.appendChild(selectorGrupo);
        tarjeta.appendChild(cabecera);

        const mensaje = crearElemento("p", { clase: "mensaje-curva", hidden: true });
        tarjeta.appendChild(mensaje);

        const contenedorGrafico = crearElemento("div", { clase: "contenedor-grafico" });
        const canvas = crearElemento("canvas", { id: "graficoPostura", "aria-label": "Gráfico de postura real e ideal", role: "img" });
        contenedorGrafico.appendChild(canvas);
        tarjeta.appendChild(contenedorGrafico);

        const estado = {
            tarjeta: tarjeta,
            selector: selector,
            mensaje: mensaje,
            contenedorGrafico: contenedorGrafico,
            canvas: canvas,
            puntos: [],
            tieneReales: false
        };

        selector.addEventListener("change", function () {
            if (selector.value) {
                cargarCurvaPostura(estado, selector.value);
            }
        });

        global.API.get("/api/lotes").then(function (lotes) {
            if (!selector.isConnected) {
                return;
            }
            selector.textContent = "";
            if (!lotes || lotes.length === 0) {
                selector.appendChild(crearElemento("option", { value: "", texto: "Sin lotes disponibles" }));
                selector.disabled = true;
                actualizarMensajeCurva(estado, "No hay lotes registrados todavía. Creá un lote para ver su curva de postura.", "aviso");
                return;
            }
            lotes.forEach(function (lote) {
                let etiqueta = "Lote " + lote.nroLote + " - " + lote.raza;
                if (lote.cantGallinasActual !== undefined && lote.cantGallinasActual !== null) {
                    etiqueta = etiqueta + " (" + lote.cantGallinasActual + " gallinas)";
                }
                selector.appendChild(crearElemento("option", {
                    value: String(lote.nroLote),
                    texto: etiqueta
                }));
            });
            selector.disabled = false;
            cargarCurvaPostura(estado, selector.value);
        }).catch(function (error) {
            if (!selector.isConnected) {
                return;
            }
            selector.textContent = "";
            selector.appendChild(crearElemento("option", { value: "", texto: "No se pudieron cargar los lotes" }));
            selector.disabled = true;
            actualizarMensajeCurva(estado, error.message, "error");
        });

        return estado;
    }

    function renderReportes() {
        mostrarVistaApp();
        limpiarContenido();
        const contenido = document.getElementById("contenido");
        contenido.appendChild(crearBotonVolver());

        const encabezado = crearElemento("section", { clase: "encabezado-modulo" }, [
            crearElemento("div", {}, [
                crearElemento("h1", { texto: "Balance y Reportes" }),
                crearElemento("p", { texto: "Resúmenes automáticos de ingresos, producción, gastos y estado sanitario." })
            ])
        ]);
        const botonActualizar = crearElemento("button", {
            type: "button",
            clase: "boton secundario pequeño",
            texto: "Actualizar reportes"
        });
        encabezado.appendChild(botonActualizar);
        contenido.appendChild(encabezado);

        const estadoResumen = construirTarjetaResumenFinanciero();
        contenido.appendChild(estadoResumen.tarjeta);

        const estadoCurva = construirTarjetaCurvaPostura();
        contenido.appendChild(estadoCurva.tarjeta);

        const grilla = crearElemento("div", { clase: "grilla-reportes" });
        const contenedores = [];
        REPORTES.forEach(function (reporte) {
            const contenedor = crearElemento("div", { clase: "tabla-contenedor" });
            contenedores.push(contenedor);
            grilla.appendChild(crearElemento("section", { clase: "tarjeta reporte-tarjeta" }, [
                crearElemento("h2", { texto: reporte.titulo }),
                crearElemento("p", { clase: "reporte-descripcion", texto: reporte.descripcion }),
                contenedor
            ]));
        });
        contenido.appendChild(grilla);

        botonActualizar.addEventListener("click", function () {
            cargarReportes(contenedores);
            estadoResumen.cargar(estadoResumen.desde.value, estadoResumen.hasta.value);
            if (estadoCurva.selector.value) {
                cargarCurvaPostura(estadoCurva, estadoCurva.selector.value);
            }
        });
        cargarReportes(contenedores);
    }

    function enrutar() {
        if (!global.Auth.estaAutenticado()) {
            mostrarLogin();
            return;
        }
        const hash = (global.location.hash || "#inicio").replace(/^#\/?/, "");
        if (hash === "login") {
            renderInicio();
            return;
        }
        if (!hash || hash === "inicio") {
            renderInicio();
            return;
        }
        if (hash === "reportes") {
            renderReportes();
            return;
        }
        if (MODULOS[hash]) {
            renderModulo(hash);
            return;
        }
        renderInicio();
    }

    function navegar(hash) {
        if (global.location.hash === hash) {
            enrutar();
        } else {
            global.location.hash = hash;
        }
    }

    document.addEventListener("DOMContentLoaded", function () {
        global.Auth.inicializar({
            alAutenticar: function () {
                global.Auth.limpiarMensaje();
                navegar("#inicio");
            },
            alCerrarSesion: function () {
                mostrarLogin();
            }
        });

        global.addEventListener(global.Auth.EVENTO_SESION_INVALIDA, function (evento) {
            mostrarLogin(evento.detail && evento.detail.mensaje);
        });
        global.addEventListener("hashchange", enrutar);
        enrutar();
    });
})(window);
