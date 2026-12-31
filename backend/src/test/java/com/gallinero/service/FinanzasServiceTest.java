package com.gallinero.service;

import com.gallinero.dto.PedidoUpdateDTO;
import com.gallinero.model.CompraAlimento;
import com.gallinero.model.GastoGeneral;
import com.gallinero.model.Pedido;
import com.gallinero.model.Vacunacion;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class FinanzasServiceTest {

    private CompraAlimentoDAOStub compraAlimentoDAOStub;
    private GastoGeneralDAOStub gastoGeneralDAOStub;
    private VacunacionDAOStub vacunacionDAOStub;
    private PedidoDAOStub pedidoDAOStub;
    private FinanzasService finanzasService;

    @BeforeEach
    public void setUp() {
        compraAlimentoDAOStub = new CompraAlimentoDAOStub();
        gastoGeneralDAOStub = new GastoGeneralDAOStub();
        vacunacionDAOStub = new VacunacionDAOStub();
        pedidoDAOStub = new PedidoDAOStub();
        finanzasService = new FinanzasService(compraAlimentoDAOStub, gastoGeneralDAOStub, vacunacionDAOStub, pedidoDAOStub);
    }

    @Test
    public void registrarCompraAlimentoValidaGuardaRegistro() throws SQLException {
        CompraAlimento compra = new CompraAlimento(LocalDate.of(2026, 1, 10), "Ponedora", 10, new BigDecimal("1500.00"), "Proveedor");

        finanzasService.registrarCompraAlimento(1, compra);

        List<CompraAlimento> compras = compraAlimentoDAOStub.listarTodas(1);
        assertEquals(1, compras.size());
        assertEquals("Ponedora", compras.get(0).getTipoAlimento());
        assertEquals(10, compras.get(0).getCantidadBolsas());
    }

    @Test
    public void registrarCompraAlimentoNulaLanzaExcepcion() {
        IllegalArgumentException excepcion = assertThrows(IllegalArgumentException.class, new org.junit.jupiter.api.function.Executable() {
            @Override
            public void execute() throws Throwable {
                finanzasService.registrarCompraAlimento(1, null);
            }
        });
        assertEquals("La compra no puede ser nula", excepcion.getMessage());
    }

    @Test
    public void registrarCompraAlimentoConDatosInvalidosLanzaExcepcion() {
        CompraAlimento sinFecha = new CompraAlimento(null, "Ponedora", 1, new BigDecimal("100.00"), "P");
        CompraAlimento sinTipo = new CompraAlimento(LocalDate.of(2026, 1, 1), " ", 1, new BigDecimal("100.00"), "P");
        CompraAlimento bolsasCero = new CompraAlimento(LocalDate.of(2026, 1, 1), "Ponedora", 0, new BigDecimal("100.00"), "P");
        CompraAlimento precioNegativo = new CompraAlimento(LocalDate.of(2026, 1, 1), "Ponedora", 1, new BigDecimal("-1.00"), "P");

        IllegalArgumentException exFecha = assertThrows(IllegalArgumentException.class, new org.junit.jupiter.api.function.Executable() {
            @Override
            public void execute() throws Throwable {
                finanzasService.registrarCompraAlimento(1, sinFecha);
            }
        });
        IllegalArgumentException exTipo = assertThrows(IllegalArgumentException.class, new org.junit.jupiter.api.function.Executable() {
            @Override
            public void execute() throws Throwable {
                finanzasService.registrarCompraAlimento(1, sinTipo);
            }
        });
        IllegalArgumentException exBolsas = assertThrows(IllegalArgumentException.class, new org.junit.jupiter.api.function.Executable() {
            @Override
            public void execute() throws Throwable {
                finanzasService.registrarCompraAlimento(1, bolsasCero);
            }
        });
        IllegalArgumentException exPrecio = assertThrows(IllegalArgumentException.class, new org.junit.jupiter.api.function.Executable() {
            @Override
            public void execute() throws Throwable {
                finanzasService.registrarCompraAlimento(1, precioNegativo);
            }
        });

        assertEquals("La fecha no puede ser nula", exFecha.getMessage());
        assertEquals("El tipo de alimento no puede ser nulo", exTipo.getMessage());
        assertEquals("La cantidad de bolsas deben ser mayores a cero", exBolsas.getMessage());
        assertEquals("El precio por bolsa no puede ser nulo ni negativo", exPrecio.getMessage());
    }

    @Test
    public void listarComprasAlimentoPorRangoValidaFechas() throws SQLException {
        compraAlimentoDAOStub.agregarCompra(1, new CompraAlimento(1, LocalDate.of(2026, 1, 1), "Ponedora", 1, new BigDecimal("100"), "P"));
        compraAlimentoDAOStub.agregarCompra(1, new CompraAlimento(2, LocalDate.of(2026, 1, 10), "Ponedora", 2, new BigDecimal("100"), "P"));
        compraAlimentoDAOStub.agregarCompra(1, new CompraAlimento(3, LocalDate.of(2026, 2, 1), "Ponedora", 3, new BigDecimal("100"), "P"));

        List<CompraAlimento> resultado = finanzasService.listarComprasAlimentoPorRango(1, LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 31));

        assertEquals(2, resultado.size());
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, new org.junit.jupiter.api.function.Executable() {
            @Override
            public void execute() throws Throwable {
                finanzasService.listarComprasAlimentoPorRango(1, LocalDate.of(2026, 2, 1), LocalDate.of(2026, 1, 1));
            }
        });
        assertEquals("La fecha desde no puede ser posterior a la fecha hasta.", ex.getMessage());
    }

    @Test
    public void registrarGastoGeneralValidoGuardaRegistro() throws SQLException {
        GastoGeneral gasto = new GastoGeneral(LocalDate.of(2026, 1, 5), "Electricidad", new BigDecimal("5000.00"));

        finanzasService.registrarGastoGeneral(1, gasto);

        List<GastoGeneral> gastos = gastoGeneralDAOStub.listarTodos(1);
        assertEquals(1, gastos.size());
        assertEquals("Electricidad", gastos.get(0).getDescripcion());
    }

    @Test
    public void registrarGastoGeneralConDatosInvalidosLanzaExcepcion() {
        GastoGeneral nulo = null;
        GastoGeneral sinFecha = new GastoGeneral(null, "Luz", new BigDecimal("10.00"));
        GastoGeneral sinDescripcion = new GastoGeneral(LocalDate.of(2026, 1, 1), " ", new BigDecimal("10.00"));
        GastoGeneral montoCero = new GastoGeneral(LocalDate.of(2026, 1, 1), "Luz", new BigDecimal("0.00"));

        IllegalArgumentException exNulo = assertThrows(IllegalArgumentException.class, new org.junit.jupiter.api.function.Executable() {
            @Override
            public void execute() throws Throwable {
                finanzasService.registrarGastoGeneral(1, nulo);
            }
        });
        IllegalArgumentException exFecha = assertThrows(IllegalArgumentException.class, new org.junit.jupiter.api.function.Executable() {
            @Override
            public void execute() throws Throwable {
                finanzasService.registrarGastoGeneral(1, sinFecha);
            }
        });
        IllegalArgumentException exDesc = assertThrows(IllegalArgumentException.class, new org.junit.jupiter.api.function.Executable() {
            @Override
            public void execute() throws Throwable {
                finanzasService.registrarGastoGeneral(1, sinDescripcion);
            }
        });
        IllegalArgumentException exMonto = assertThrows(IllegalArgumentException.class, new org.junit.jupiter.api.function.Executable() {
            @Override
            public void execute() throws Throwable {
                finanzasService.registrarGastoGeneral(1, montoCero);
            }
        });

        assertEquals("El gasto no puede ser nulo", exNulo.getMessage());
        assertEquals("La fecha no puede ser nula", exFecha.getMessage());
        assertEquals("La descripcion no puede ser nula", exDesc.getMessage());
        assertEquals("El monto no puede ser nulo y debe ser mayor a cero", exMonto.getMessage());
    }

    @Test
    public void registrarPedidoValidoNormalizaTipoYGuarda() throws SQLException {
        Pedido pedido = new Pedido(LocalDate.of(2026, 1, 10), new BigDecimal("10.00"), "GRANDE", new BigDecimal("2500.00"), "Cliente", null);

        finanzasService.registrarPedido(1, pedido);

        List<Pedido> pedidos = pedidoDAOStub.listarTodos(1);
        assertEquals(1, pedidos.size());
        assertEquals("grande", pedidos.get(0).getTipoMaplePedido());
        assertEquals(Pedido.ESTADO_PENDIENTE, pedidos.get(0).getEstado());
    }

    @Test
    public void actualizarPedidoCambiaEstadoYNormaliza() throws SQLException {
        pedidoDAOStub.agregarPedido(1, new Pedido(1, LocalDate.of(2026, 1, 10), new BigDecimal("2"), "grande", new BigDecimal("1000"), "C", Pedido.ESTADO_PENDIENTE));
        PedidoUpdateDTO dto = new PedidoUpdateDTO();
        dto.setEstado("entregado");

        Pedido actualizado = finanzasService.actualizarPedido(1, 1, dto);

        assertEquals(Pedido.ESTADO_ENTREGADO, actualizado.getEstado());
        assertEquals(Pedido.ESTADO_ENTREGADO, pedidoDAOStub.buscarPorId(1, 1).get().getEstado());
    }

    @Test
    public void registrarPedidoConDatosInvalidosLanzaExcepcion() {
        Pedido sinFecha = new Pedido(null, new BigDecimal("1"), "grande", new BigDecimal("100"), "C", Pedido.ESTADO_PENDIENTE);
        Pedido cantidadCero = new Pedido(LocalDate.of(2026, 1, 1), new BigDecimal("0"), "grande", new BigDecimal("100"), "C", Pedido.ESTADO_PENDIENTE);
        Pedido precioNegativo = new Pedido(LocalDate.of(2026, 1, 1), new BigDecimal("1"), "grande", new BigDecimal("-1"), "C", Pedido.ESTADO_PENDIENTE);
        Pedido tipoInvalido = new Pedido(LocalDate.of(2026, 1, 1), new BigDecimal("1"), "gigante", new BigDecimal("100"), "C", Pedido.ESTADO_PENDIENTE);
        Pedido estadoInvalido = new Pedido(LocalDate.of(2026, 1, 1), new BigDecimal("1"), "grande", new BigDecimal("100"), "C", "FINALIZADO");

        IllegalArgumentException exFecha = assertThrows(IllegalArgumentException.class, new org.junit.jupiter.api.function.Executable() {
            @Override
            public void execute() throws Throwable {
                finanzasService.registrarPedido(1, sinFecha);
            }
        });
        IllegalArgumentException exCantidad = assertThrows(IllegalArgumentException.class, new org.junit.jupiter.api.function.Executable() {
            @Override
            public void execute() throws Throwable {
                finanzasService.registrarPedido(1, cantidadCero);
            }
        });
        IllegalArgumentException exPrecio = assertThrows(IllegalArgumentException.class, new org.junit.jupiter.api.function.Executable() {
            @Override
            public void execute() throws Throwable {
                finanzasService.registrarPedido(1, precioNegativo);
            }
        });
        IllegalArgumentException exTipo = assertThrows(IllegalArgumentException.class, new org.junit.jupiter.api.function.Executable() {
            @Override
            public void execute() throws Throwable {
                finanzasService.registrarPedido(1, tipoInvalido);
            }
        });
        IllegalArgumentException exEstado = assertThrows(IllegalArgumentException.class, new org.junit.jupiter.api.function.Executable() {
            @Override
            public void execute() throws Throwable {
                finanzasService.registrarPedido(1, estadoInvalido);
            }
        });

        assertEquals("La fecha del pedido es obligatoria", exFecha.getMessage());
        assertEquals("La cantidad de maples debe ser mayor a cero", exCantidad.getMessage());
        assertEquals("El precio por maple no puede ser nulo ni negativo", exPrecio.getMessage());
        assertEquals("Tipo de maple inválido. Valores permitidos: prepostura, medianito, mediano, grande, extra, jumbo", exTipo.getMessage());
        assertEquals("Estado de pedido inválido. Valores permitidos: PENDIENTE, ENTREGADO, VENDIDO", exEstado.getMessage());
    }

    @Test
    public void confirmarVentaPedidoMarcaComoVendido() throws SQLException {
        pedidoDAOStub.agregarPedido(1, new Pedido(1, LocalDate.of(2026, 1, 10), new BigDecimal("2"), "grande", new BigDecimal("1000"), "C", Pedido.ESTADO_PENDIENTE));

        finanzasService.confirmarVentaPedido(1, 1);

        assertEquals(Pedido.ESTADO_VENDIDO, pedidoDAOStub.buscarPorId(1, 1).get().getEstado());
    }

    @Test
    public void confirmarVentaPedidoConCasosInvalidosLanzaExcepcion() throws SQLException {
        pedidoDAOStub.agregarPedido(1, new Pedido(1, LocalDate.of(2026, 1, 10), new BigDecimal("2"), "grande", new BigDecimal("1000"), "C", Pedido.ESTADO_VENDIDO));

        IllegalArgumentException exId = assertThrows(IllegalArgumentException.class, new org.junit.jupiter.api.function.Executable() {
            @Override
            public void execute() throws Throwable {
                finanzasService.confirmarVentaPedido(1, 0);
            }
        });
        IllegalArgumentException exNoExiste = assertThrows(IllegalArgumentException.class, new org.junit.jupiter.api.function.Executable() {
            @Override
            public void execute() throws Throwable {
                finanzasService.confirmarVentaPedido(1, 99);
            }
        });
        IllegalStateException exYaVendido = assertThrows(IllegalStateException.class, new org.junit.jupiter.api.function.Executable() {
            @Override
            public void execute() throws Throwable {
                finanzasService.confirmarVentaPedido(1, 1);
            }
        });

        assertEquals("El identificador del pedido debe ser mayor a cero", exId.getMessage());
        assertEquals("No existe un pedido registrado con el ID: 99", exNoExiste.getMessage());
        assertEquals("El pedido con ID 1 ya se encuentra marcado como vendido", exYaVendido.getMessage());
    }

    @Test
    public void listadosDePedidosFiltranCorrectamente() throws SQLException {
        pedidoDAOStub.agregarPedido(1, new Pedido(1, LocalDate.of(2026, 1, 1), new BigDecimal("1"), "grande", new BigDecimal("100"), "A", Pedido.ESTADO_PENDIENTE));
        pedidoDAOStub.agregarPedido(1, new Pedido(2, LocalDate.of(2026, 1, 15), new BigDecimal("1"), "grande", new BigDecimal("100"), "B", Pedido.ESTADO_VENDIDO));
        pedidoDAOStub.agregarPedido(1, new Pedido(3, LocalDate.of(2026, 2, 1), new BigDecimal("1"), "grande", new BigDecimal("100"), "C", Pedido.ESTADO_PENDIENTE));

        List<Pedido> pendientes = finanzasService.listarPedidosPendientes(1);
        List<Pedido> vendidos = finanzasService.listarPedidosVendidos(1);
        List<Pedido> porRango = finanzasService.listarPedidosPorRango(1, LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 31));

        assertEquals(2, pendientes.size());
        assertEquals(1, vendidos.size());
        assertEquals(2, porRango.size());
    }

    @Test
    public void calculosDeEgresosIngresosYBalanceSonCorrectos() throws SQLException {
        compraAlimentoDAOStub.agregarCompra(1, new CompraAlimento(1, LocalDate.of(2026, 1, 5), "Ponedora", 2, new BigDecimal("1000.00"), "P"));
        compraAlimentoDAOStub.agregarCompra(1, new CompraAlimento(2, LocalDate.of(2026, 2, 5), "Ponedora", 1, new BigDecimal("500.00"), "P"));

        gastoGeneralDAOStub.agregarGasto(1, new GastoGeneral(1, LocalDate.of(2026, 1, 6), "Luz", new BigDecimal("300.00")));
        gastoGeneralDAOStub.agregarGasto(1, new GastoGeneral(2, LocalDate.of(2026, 2, 6), "Agua", new BigDecimal("100.00")));

        vacunacionDAOStub.agregarVacunacion(1, new Vacunacion(1, LocalDate.of(2026, 1, 15), "Newcastle", "Oral", null, "", new BigDecimal("500.00")));
        vacunacionDAOStub.agregarVacunacion(1, new Vacunacion(1, LocalDate.of(2026, 2, 15), "Bronquitis", "Ocular", null, "", new BigDecimal("250.00")));

        pedidoDAOStub.agregarPedido(1, new Pedido(1, LocalDate.of(2026, 1, 10), new BigDecimal("2.00"), "grande", new BigDecimal("1000.00"), "A", Pedido.ESTADO_VENDIDO));
        pedidoDAOStub.agregarPedido(1, new Pedido(2, LocalDate.of(2026, 1, 11), new BigDecimal("5.00"), "grande", new BigDecimal("1000.00"), "B", Pedido.ESTADO_ENTREGADO));
        pedidoDAOStub.agregarPedido(1, new Pedido(3, LocalDate.of(2026, 2, 10), new BigDecimal("1.00"), "grande", new BigDecimal("800.00"), "C", Pedido.ESTADO_VENDIDO));

        assertEquals(new BigDecimal("2500.00"), finanzasService.calcularTotalEgresosAlimento(1));
        assertEquals(new BigDecimal("2000.00"), finanzasService.calcularEgresosAlimentoPorRango(1, LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 31)));
        assertEquals(75, finanzasService.calcularTotalKilogramosAlimento(1));
        assertEquals(50, finanzasService.calcularKilogramosAlimentoPorRango(1, LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 31)));
        assertEquals(new BigDecimal("400.00"), finanzasService.calcularTotalGastosGenerales(1));
        assertEquals(new BigDecimal("300.00"), finanzasService.calcularGastosGeneralesPorRango(1, LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 31)));
        assertEquals(new BigDecimal("750.00"), finanzasService.calcularTotalEgresosVacunacion(1));
        assertEquals(new BigDecimal("500.00"), finanzasService.calcularEgresosVacunacionPorRango(1, LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 31)));
        assertEquals(new BigDecimal("3650.00"), finanzasService.calcularTotalEgresos(1));
        assertEquals(new BigDecimal("2800.00"), finanzasService.calcularEgresosPorRango(1, LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 31)));
        assertEquals(0, new BigDecimal("2800.00").compareTo(finanzasService.calcularTotalIngresosVentas(1)));
        assertEquals(0, new BigDecimal("2000.00").compareTo(finanzasService.calcularIngresosVentasPorRango(1, LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 31))));
        assertEquals(0, new BigDecimal("-850.00").compareTo(finanzasService.calcularBalanceNetoHistorico(1)));
        assertEquals(0, new BigDecimal("-800.00").compareTo(finanzasService.calcularBalanceNetoPorRango(1, LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 31))));
    }
}
