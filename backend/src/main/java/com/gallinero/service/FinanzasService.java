package com.gallinero.service;

import com.gallinero.dto.CompraAlimentoUpdateDTO;
import com.gallinero.dto.GastoGeneralUpdateDTO;
import com.gallinero.dto.PedidoUpdateDTO;
import com.gallinero.model.CompraAlimento;
import com.gallinero.model.GastoGeneral;
import com.gallinero.model.Pedido;
import com.gallinero.repository.CompraAlimentoDAO;
import com.gallinero.repository.GastoGeneralDAO;
import com.gallinero.repository.PedidoDAO;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * Servicio centralizado de lógica de negocio para la gestión financiera y comercial
 * del establecimiento avícola.
 * <p>
 * Coordina las validaciones y operaciones sobre compras de alimento balanceado,
 * gastos generales operativos y pedidos/ventas de maples de huevos, además de
 * calcular métricas consolidadas de ingresos, egresos, volumen de alimento y balance neto.
 * </p>
 *
 * @see CompraAlimentoDAO
 * @see GastoGeneralDAO
 * @see PedidoDAO
 */
public class FinanzasService {

    private static final Set<String> TIPOS_MAPLE_VALIDOS = Set.of(
            "prepostura", "medianito", "mediano", "grande", "extra", "jumbo"
    );

    private final CompraAlimentoDAO compraAlimentoDAO;
    private final GastoGeneralDAO gastoGeneralDAO;
    private final PedidoDAO pedidoDAO;

    /**
     * Construye el servicio financiero inyectando las dependencias de acceso a datos requeridas.
     *
     * @param compraAlimentoDAO DAO para la persistencia de compras de alimento.
     * @param gastoGeneralDAO   DAO para la persistencia de gastos generales.
     * @param pedidoDAO         DAO para la persistencia de pedidos y ventas.
     * @throws NullPointerException Si alguno de los DAOs proporcionados es {@code null}.
     */
    public FinanzasService(CompraAlimentoDAO compraAlimentoDAO, GastoGeneralDAO gastoGeneralDAO, PedidoDAO pedidoDAO){
        this.compraAlimentoDAO = Objects.requireNonNull(compraAlimentoDAO, "compraAlimentoDAO no puede ser nulo");
        this.gastoGeneralDAO = Objects.requireNonNull(gastoGeneralDAO, "gastoGeneralDAO no puede ser nulo");
        this.pedidoDAO = Objects.requireNonNull(pedidoDAO, "pedidoDAO no puede ser nulo");
    }

    // =========================================================================
    // 1. GESTIÓN DE COMPRAS DE ALIMENTO
    // =========================================================================

    /**
     * Valida y registra una nueva compra de alimento balanceado.
     *
     * @param compra Entidad {@link CompraAlimento} a registrar.
     * @throws IllegalArgumentException Si los datos obligatorios son nulos o los valores numéricos son inválidos.
     * @throws SQLException             Si ocurre un error en la capa de persistencia.
     */
    public void registrarCompraAlimento(CompraAlimento compra) throws SQLException {
        if(compra == null){
            throw new IllegalArgumentException("La compra no puede ser nula");
        }
        if(compra.getFechaCompra() == null){
            throw new IllegalArgumentException("La fecha no puede ser nula");
        }
        if(compra.getTipoAlimento() == null || compra.getTipoAlimento().isBlank()){
            throw new IllegalArgumentException("El tipo de alimento no puede ser nulo");
        }
        if(compra.getCantidadBolsas() <= 0){
            throw new IllegalArgumentException("La cantidad de bolsas deben ser mayores a cero");
        }
        if(compra.getPrecioPorBolsa() == null || compra.getPrecioPorBolsa().compareTo(BigDecimal.ZERO) < 0){
            throw new IllegalArgumentException("El precio por bolsa no puede ser nulo ni negativo");
        }

        compraAlimentoDAO.insertarCompra(compra);
    }

    /**
     * Aplica una actualización parcial a una compra de alimento existente.
     *
     * @param idCompra Identificador único de la compra a modificar.
     * @param dto      Campos a actualizar. Solo se aplican los valores no nulos.
     * @return La compra con los valores ya actualizados.
     * @throws IllegalArgumentException Si el identificador es inválido, la compra no existe o los datos finales no son válidos.
     * @throws SQLException             Si ocurre un error en la capa de persistencia.
     */
    public CompraAlimento actualizarCompraAlimento(int idCompra, CompraAlimentoUpdateDTO dto) throws SQLException {
        if (idCompra <= 0) {
            throw new IllegalArgumentException("El identificador de la compra debe ser mayor a cero");
        }
        if (dto == null) {
            throw new IllegalArgumentException("Los datos de actualización de la compra son obligatorios");
        }

        Optional<CompraAlimento> compraOpcional = compraAlimentoDAO.buscarPorId(idCompra);
        if (compraOpcional.isEmpty()) {
            throw new IllegalArgumentException("No existe una compra registrada con el ID: " + idCompra);
        }

        CompraAlimento compra = compraOpcional.get();
        if (dto.getFechaCompra() != null) {
            compra.setFechaCompra(dto.getFechaCompra());
        }
        if (dto.getTipoAlimento() != null) {
            compra.setTipoAlimento(dto.getTipoAlimento().trim());
        }
        if (dto.getCantidadBolsas() != null) {
            compra.setCantidadBolsas(dto.getCantidadBolsas());
        }
        if (dto.getPrecioPorBolsa() != null) {
            compra.setPrecioPorBolsa(dto.getPrecioPorBolsa());
        }
        if (dto.getProveedor() != null) {
            compra.setProveedor(dto.getProveedor().trim());
        }

        if (compra.getFechaCompra() == null) {
            throw new IllegalArgumentException("La fecha no puede ser nula");
        }
        if (compra.getTipoAlimento() == null || compra.getTipoAlimento().isBlank()) {
            throw new IllegalArgumentException("El tipo de alimento no puede ser nulo");
        }
        if (compra.getCantidadBolsas() <= 0) {
            throw new IllegalArgumentException("La cantidad de bolsas deben ser mayores a cero");
        }
        if (compra.getPrecioPorBolsa() == null || compra.getPrecioPorBolsa().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("El precio por bolsa no puede ser nulo ni negativo");
        }

        compraAlimentoDAO.actualizar(compra);
        return compra;
    }

    /**
     * Obtiene el listado completo de compras de alimento registradas.
     *
     * @return Lista de {@link CompraAlimento}.
     * @throws SQLException Si ocurre un error al consultar la base de datos.
     */
    public List<CompraAlimento> listarComprasAlimento() throws SQLException {
       return compraAlimentoDAO.listarTodas();
    }

    /**
     * Lista las compras de alimento efectuadas dentro de un rango de fechas inclusivo.
     *
     * @param desde Fecha inicial del período (inclusive).
     * @param hasta Fecha final del período (inclusive).
     * @return Lista de {@link CompraAlimento} dentro del período.
     * @throws IllegalArgumentException Si alguna fecha es nula o {@code desde} es posterior a {@code hasta}.
     * @throws SQLException             Si ocurre un error al consultar la base de datos.
     */
    public List<CompraAlimento> listarComprasAlimentoPorRango(LocalDate desde, LocalDate hasta) throws SQLException {
        validarRangoFechas(desde, hasta);
        return compraAlimentoDAO.listarPorRangoFechas(desde, hasta);
    }

    // =========================================================================
    // 2. GESTIÓN DE GASTOS GENERALES
    // =========================================================================

    /**
     * Valida y registra un nuevo gasto general operativo.
     *
     * @param gasto Entidad {@link GastoGeneral} a registrar.
     * @throws IllegalArgumentException Si la fecha, descripción o monto son inválidos.
     * @throws SQLException             Si ocurre un error en la capa de persistencia.
     */
    public void registrarGastoGeneral(GastoGeneral gasto) throws SQLException {
        if(gasto == null){
            throw new IllegalArgumentException("El gasto no puede ser nulo");
        }
        if(gasto.getFechaGasto() == null){
            throw new IllegalArgumentException("La fecha no puede ser nula");
        }
        if(gasto.getDescripcion() == null || gasto.getDescripcion().isBlank()){
            throw new IllegalArgumentException("La descripcion no puede ser nula");
        }
        if(gasto.getMonto() == null || gasto.getMonto().compareTo(BigDecimal.ZERO) <= 0){
            throw new IllegalArgumentException("El monto no puede ser nulo y debe ser mayor a cero");
        }

        gastoGeneralDAO.insertarGasto(gasto);
    }

    /**
     * Aplica una actualización parcial a un gasto general existente.
     *
     * @param idGasto Identificador único del gasto a modificar.
     * @param dto     Campos a actualizar. Solo se aplican los valores no nulos.
     * @return El gasto con los valores ya actualizados.
     * @throws IllegalArgumentException Si el identificador es inválido, el gasto no existe o los datos finales no son válidos.
     * @throws SQLException             Si ocurre un error en la capa de persistencia.
     */
    public GastoGeneral actualizarGastoGeneral(int idGasto, GastoGeneralUpdateDTO dto) throws SQLException {
        if (idGasto <= 0) {
            throw new IllegalArgumentException("El identificador del gasto debe ser mayor a cero");
        }
        if (dto == null) {
            throw new IllegalArgumentException("Los datos de actualización del gasto son obligatorios");
        }

        Optional<GastoGeneral> gastoOpcional = gastoGeneralDAO.buscarPorId(idGasto);
        if (gastoOpcional.isEmpty()) {
            throw new IllegalArgumentException("No existe un gasto registrado con el ID: " + idGasto);
        }

        GastoGeneral gasto = gastoOpcional.get();
        if (dto.getFechaGasto() != null) {
            gasto.setFechaGasto(dto.getFechaGasto());
        }
        if (dto.getDescripcion() != null) {
            gasto.setDescripcion(dto.getDescripcion().trim());
        }
        if (dto.getMonto() != null) {
            gasto.setMonto(dto.getMonto());
        }

        if (gasto.getFechaGasto() == null) {
            throw new IllegalArgumentException("La fecha no puede ser nula");
        }
        if (gasto.getDescripcion() == null || gasto.getDescripcion().isBlank()) {
            throw new IllegalArgumentException("La descripcion no puede ser nula");
        }
        if (gasto.getMonto() == null || gasto.getMonto().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El monto no puede ser nulo y debe ser mayor a cero");
        }

        gastoGeneralDAO.actualizar(gasto);
        return gasto;
    }

    /**
     * Obtiene el listado completo de gastos generales registrados.
     *
     * @return Lista de {@link GastoGeneral}.
     * @throws SQLException Si ocurre un error al consultar la base de datos.
     */
    public List<GastoGeneral> listarGastosGenerales() throws SQLException {
        return gastoGeneralDAO.listarTodos();
    }

    /**
     * Lista los gastos generales ocurridos dentro de un rango de fechas inclusivo.
     *
     * @param desde Fecha inicial del período (inclusive).
     * @param hasta Fecha final del período (inclusive).
     * @return Lista de {@link GastoGeneral} dentro del período.
     * @throws IllegalArgumentException Si alguna fecha es nula o {@code desde} es posterior a {@code hasta}.
     * @throws SQLException             Si ocurre un error al consultar la base de datos.
     */
    public List<GastoGeneral> listarGastosGeneralesPorRango(LocalDate desde, LocalDate hasta) throws SQLException {
        validarRangoFechas(desde, hasta);
        return gastoGeneralDAO.listarPorRangoFechas(desde, hasta);
    }

    // =========================================================================
    // 3. GESTIÓN DE PEDIDOS Y VENTAS
    // =========================================================================

    /**
     * Valida y registra un nuevo pedido de maples de huevos.
     *
     * @param pedido Entidad {@link Pedido} a registrar.
     * @throws IllegalArgumentException Si algún campo obligatorio es inválido o el tipo de maple no pertenece al dominio.
     * @throws SQLException             Si ocurre un error en la capa de persistencia.
     */
    public void registrarPedido(Pedido pedido) throws SQLException {
        if(pedido == null){
            throw new IllegalArgumentException("El pedido no puede ser nulo");
        }
        if (pedido.getFechaPedido() == null) {
            throw new IllegalArgumentException("La fecha del pedido es obligatoria");
        }
        if (pedido.getCantidadMaples() == null || pedido.getCantidadMaples().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("La cantidad de maples debe ser mayor a cero");
        }
        if (pedido.getPrecioPorMaple() == null || pedido.getPrecioPorMaple().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("El precio por maple no puede ser nulo ni negativo");
        }
        if (pedido.getTipoMaplePedido() == null || !TIPOS_MAPLE_VALIDOS.contains(pedido.getTipoMaplePedido().toLowerCase())) {
            throw new IllegalArgumentException("Tipo de maple inválido. Valores permitidos: prepostura, medianito, mediano, grande, extra, jumbo");
        }

        pedido.setTipoMaplePedido(pedido.getTipoMaplePedido().toLowerCase());
        pedidoDAO.insertarPedido(pedido);
    }

    /**
     * Aplica una actualización parcial a un pedido existente.
     *
     * @param idPedido Identificador único del pedido a modificar.
     * @param dto      Campos a actualizar. Solo se aplican los valores no nulos.
     * @return El pedido con los valores ya actualizados.
     * @throws IllegalArgumentException Si el identificador es inválido, el pedido no existe o los datos finales no son válidos.
     * @throws SQLException             Si ocurre un error en la capa de persistencia.
     */
    public Pedido actualizarPedido(int idPedido, PedidoUpdateDTO dto) throws SQLException {
        if (idPedido <= 0) {
            throw new IllegalArgumentException("El identificador del pedido debe ser mayor a cero");
        }
        if (dto == null) {
            throw new IllegalArgumentException("Los datos de actualización del pedido son obligatorios");
        }

        Optional<Pedido> pedidoOpcional = pedidoDAO.buscarPorId(idPedido);
        if (pedidoOpcional.isEmpty()) {
            throw new IllegalArgumentException("No existe un pedido registrado con el ID: " + idPedido);
        }

        Pedido pedido = pedidoOpcional.get();
        if (dto.getFechaPedido() != null) {
            pedido.setFechaPedido(dto.getFechaPedido());
        }
        if (dto.getCantidadMaples() != null) {
            pedido.setCantidadMaples(dto.getCantidadMaples());
        }
        if (dto.getTipoMaplePedido() != null) {
            pedido.setTipoMaplePedido(dto.getTipoMaplePedido().trim());
        }
        if (dto.getPrecioPorMaple() != null) {
            pedido.setPrecioPorMaple(dto.getPrecioPorMaple());
        }
        if (dto.getCliente() != null) {
            pedido.setCliente(dto.getCliente().trim());
        }
        if (dto.getVendido() != null) {
            pedido.setVendido(dto.getVendido());
        }

        if (pedido.getFechaPedido() == null) {
            throw new IllegalArgumentException("La fecha del pedido es obligatoria");
        }
        if (pedido.getCantidadMaples() == null || pedido.getCantidadMaples().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("La cantidad de maples debe ser mayor a cero");
        }
        if (pedido.getPrecioPorMaple() == null || pedido.getPrecioPorMaple().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("El precio por maple no puede ser nulo ni negativo");
        }
        if (pedido.getTipoMaplePedido() == null
                || !TIPOS_MAPLE_VALIDOS.contains(pedido.getTipoMaplePedido().toLowerCase())) {
            throw new IllegalArgumentException("Tipo de maple inválido. Valores permitidos: prepostura, medianito, mediano, grande, extra, jumbo");
        }

        pedido.setTipoMaplePedido(pedido.getTipoMaplePedido().toLowerCase());
        pedidoDAO.actualizar(pedido);
        return pedido;
    }

    /**
     * Confirma la entrega y cobro de un pedido pendiente, marcándolo como vendido.
     *
     * @param idPedido Identificador único del pedido.
     * @throws IllegalArgumentException Si el ID es inválido o el pedido no existe.
     * @throws IllegalStateException    Si el pedido ya se encontraba marcado como vendido.
     * @throws SQLException             Si ocurre un error en la capa de persistencia.
     */
    public void confirmarVentaPedido(int idPedido) throws SQLException {
        if(idPedido <= 0){
            throw new IllegalArgumentException("El identificador del pedido debe ser mayor a cero");
        }
        
        Optional<Pedido> optionalPedido = pedidoDAO.buscarPorId(idPedido);
        if(optionalPedido.isEmpty()){
            throw new IllegalArgumentException("No existe un pedido registrado con el ID: " + idPedido);
        }

        Pedido pedido = optionalPedido.get();
        if (pedido.isVendido()) {
            throw new IllegalStateException("El pedido con ID " + idPedido + " ya se encuentra marcado como vendido");
        }

        boolean actualizado = pedidoDAO.marcarComoVendido(idPedido);
        if (!actualizado) {
            throw new IllegalStateException("No se pudo confirmar la venta del pedido con ID: " + idPedido);
        }
    }

    /**
     * Obtiene el listado completo de pedidos registrados.
     *
     * @return Lista de {@link Pedido}.
     * @throws SQLException Si ocurre un error al consultar la base de datos.
     */
    public List<Pedido> listarPedidos() throws SQLException {
        return pedidoDAO.listarTodos();
    }

    /**
     * Obtiene los pedidos que aún se encuentran pendientes de entrega/cobro.
     *
     * @return Lista de {@link Pedido} con {@code vendido == false}.
     * @throws SQLException Si ocurre un error al consultar la base de datos.
     */
    public List<Pedido> listarPedidosPendientes() throws SQLException {
        return pedidoDAO.listarPorEstado(false);
    }

    /**
     * Obtiene los pedidos que ya fueron concretados y cobrados.
     *
     * @return Lista de {@link Pedido} con {@code vendido == true}.
     * @throws SQLException Si ocurre un error al consultar la base de datos.
     */
    public List<Pedido> listarPedidosVendidos() throws SQLException {
        return pedidoDAO.listarPorEstado(true);
    }

    /**
     * Lista los pedidos cuya fecha pactada se encuentra dentro de un rango de fechas inclusivo.
     *
     * @param desde Fecha inicial del período (inclusive).
     * @param hasta Fecha final del período (inclusive).
     * @return Lista de {@link Pedido} dentro del período.
     * @throws IllegalArgumentException Si alguna fecha es nula o {@code desde} es posterior a {@code hasta}.
     * @throws SQLException             Si ocurre un error al consultar la base de datos.
     */
    public List<Pedido> listarPedidosPorRango(LocalDate desde, LocalDate hasta) throws SQLException {
        validarRangoFechas(desde, hasta);
        return pedidoDAO.listarPorRangoFechas(desde, hasta);
    }

    // =========================================================================
    // 4. CÁLCULOS Y REPORTES FINANCIEROS
    // =========================================================================

    /**
     * Calcula el gasto total histórico acumulado en compras de alimento balanceado.
     *
     * @return Importe total gastado en alimento.
     * @throws SQLException Si ocurre un error al consultar la base de datos.
     */
    public BigDecimal calcularTotalEgresosAlimento() throws SQLException {
        List<CompraAlimento> gastoAlimentos = compraAlimentoDAO.listarTodas();
        BigDecimal monto = BigDecimal.ZERO;

        for (CompraAlimento compra : gastoAlimentos) {
            monto = monto.add(compra.calcularPrecioTotal());
        }

        return monto;
    }

    /**
     * Calcula el gasto acumulado en compras de alimento balanceado dentro de un período.
     *
     * @param desde Fecha inicial del período (inclusive).
     * @param hasta Fecha final del período (inclusive).
     * @return Importe gastado en alimento durante el período.
     * @throws IllegalArgumentException Si el rango de fechas es inválido.
     * @throws SQLException             Si ocurre un error al consultar la base de datos.
     */
    public BigDecimal calcularEgresosAlimentoPorRango(LocalDate desde, LocalDate hasta) throws SQLException {
        validarRangoFechas(desde, hasta);
        List<CompraAlimento> gastoAlimentos = compraAlimentoDAO.listarPorRangoFechas(desde, hasta);
        BigDecimal monto = BigDecimal.ZERO;

        for (CompraAlimento compra : gastoAlimentos) {
            monto = monto.add(compra.calcularPrecioTotal());
        }

        return monto;
    }

    /**
     * Calcula el volumen total histórico en kilogramos de alimento adquirido,
     * considerando bolsas estándar de {@value CompraAlimento#PESO_BOLSA_KG} kg.
     *
     * @return Total histórico de kilogramos de alimento comprados.
     * @throws SQLException Si ocurre un error al consultar la base de datos.
     */
    public int calcularTotalKilogramosAlimento() throws SQLException {
        List<CompraAlimento> compras = compraAlimentoDAO.listarTodas();

        int totalKg = 0;
        for (CompraAlimento compra : compras) {
            totalKg += compra.calcularKilogramosTotales();
        }
        return totalKg;
    }

    /**
     * Calcula el volumen en kilogramos de alimento adquirido dentro de un período,
     * considerando bolsas estándar de {@value CompraAlimento#PESO_BOLSA_KG} kg.
     *
     * @param desde Fecha inicial del período (inclusive).
     * @param hasta Fecha final del período (inclusive).
     * @return Kilogramos de alimento comprados en el período.
     * @throws IllegalArgumentException Si el rango de fechas es inválido.
     * @throws SQLException             Si ocurre un error al consultar la base de datos.
     */
    public int calcularKilogramosAlimentoPorRango(LocalDate desde, LocalDate hasta) throws SQLException {
        validarRangoFechas(desde, hasta);
        List<CompraAlimento> compras = compraAlimentoDAO.listarPorRangoFechas(desde, hasta);

        int totalKg = 0;
        for (CompraAlimento compra : compras) {
            totalKg += compra.calcularKilogramosTotales();
        }
        return totalKg;
    }

    /**
     * Calcula el gasto total histórico acumulado en gastos generales operativos.
     *
     * @return Importe total de gastos generales.
     * @throws SQLException Si ocurre un error al consultar la base de datos.
     */
    public BigDecimal calcularTotalGastosGenerales() throws SQLException {
        List<GastoGeneral> gastoGenerales = gastoGeneralDAO.listarTodos();
        BigDecimal monto = BigDecimal.ZERO;

        for (GastoGeneral gasto : gastoGenerales) {
            monto = monto.add(gasto.getMonto());
        }

        return monto;
    }

    /**
     * Calcula el gasto acumulado en gastos generales operativos dentro de un período.
     *
     * @param desde Fecha inicial del período (inclusive).
     * @param hasta Fecha final del período (inclusive).
     * @return Importe de gastos generales en el período.
     * @throws IllegalArgumentException Si el rango de fechas es inválido.
     * @throws SQLException             Si ocurre un error al consultar la base de datos.
     */
    public BigDecimal calcularGastosGeneralesPorRango(LocalDate desde, LocalDate hasta) throws SQLException {
        validarRangoFechas(desde, hasta);
        List<GastoGeneral> gastoGenerales = gastoGeneralDAO.listarPorRangoFechas(desde, hasta);
        BigDecimal monto = BigDecimal.ZERO;

        for (GastoGeneral gasto : gastoGenerales) {
            monto = monto.add(gasto.getMonto());
        }

        return monto;
    }

    /**
     * Calcula los egresos totales históricos del establecimiento (alimento + gastos generales).
     *
     * @return Suma total de egresos históricos.
     * @throws SQLException Si ocurre un error al consultar la base de datos.
     */
    public BigDecimal calcularTotalEgresos() throws SQLException {
        BigDecimal gastosAlimentos = calcularTotalEgresosAlimento();
        BigDecimal gastosGenerales = calcularTotalGastosGenerales();
        return gastosAlimentos.add(gastosGenerales);
    }

    /**
     * Calcula los egresos del establecimiento (alimento + gastos generales) dentro de un período.
     *
     * @param desde Fecha inicial del período (inclusive).
     * @param hasta Fecha final del período (inclusive).
     * @return Suma de egresos del período.
     * @throws IllegalArgumentException Si el rango de fechas es inválido.
     * @throws SQLException             Si ocurre un error al consultar la base de datos.
     */
    public BigDecimal calcularEgresosPorRango(LocalDate desde, LocalDate hasta) throws SQLException {
        BigDecimal gastosAlimentos = calcularEgresosAlimentoPorRango(desde, hasta);
        BigDecimal gastosGenerales = calcularGastosGeneralesPorRango(desde, hasta);
        return gastosAlimentos.add(gastosGenerales);
    }

    /**
     * Calcula los ingresos reales históricos por ventas de maples concretadas ({@code vendido == true}).
     * Los pedidos pendientes no se contabilizan como ingreso efectivo.
     *
     * @return Importe total ingresado por pedidos vendidos.
     * @throws SQLException Si ocurre un error al consultar la base de datos.
     */
    public BigDecimal calcularTotalIngresosVentas() throws SQLException {
        List<Pedido> pedidos = pedidoDAO.listarTodos();
        BigDecimal monto = BigDecimal.ZERO;

        for (Pedido pedido : pedidos) {
            if (pedido.isVendido()) {
                monto = monto.add(pedido.calcularTotal());
            }
        }
        return monto;
    }

    /**
     * Calcula los ingresos reales por ventas de maples concretadas ({@code vendido == true})
     * dentro de un período. Los pedidos pendientes no se contabilizan como ingreso efectivo.
     *
     * @param desde Fecha inicial del período (inclusive).
     * @param hasta Fecha final del período (inclusive).
     * @return Importe ingresado por pedidos vendidos en el período.
     * @throws IllegalArgumentException Si el rango de fechas es inválido.
     * @throws SQLException             Si ocurre un error al consultar la base de datos.
     */
    public BigDecimal calcularIngresosVentasPorRango(LocalDate desde, LocalDate hasta) throws SQLException {
        validarRangoFechas(desde, hasta);
        List<Pedido> pedidos = pedidoDAO.listarPorRangoFechas(desde, hasta);
        BigDecimal monto = BigDecimal.ZERO;

        for (Pedido pedido : pedidos) {
            if (pedido.isVendido()) {
                monto = monto.add(pedido.calcularTotal());
            }
        }
        return monto;
    }

    /**
     * Calcula el balance neto histórico (ingresos por ventas cobradas menos egresos totales).
     *
     * @return Resultado neto histórico (positivo indica ganancia; negativo indica pérdida).
     * @throws SQLException Si ocurre un error al consultar la base de datos.
     */
    public BigDecimal calcularBalanceNetoHistorico() throws SQLException {
        BigDecimal ingresos = calcularTotalIngresosVentas();
        BigDecimal egresos = calcularTotalEgresos();
        return ingresos.subtract(egresos);
    }

    /**
     * Calcula el balance neto (ingresos por ventas cobradas menos egresos totales) en un período.
     *
     * @param desde Fecha inicial del período (inclusive).
     * @param hasta Fecha final del período (inclusive).
     * @return Resultado neto del período (positivo indica ganancia; negativo indica pérdida).
     * @throws IllegalArgumentException Si el rango de fechas es inválido.
     * @throws SQLException             Si ocurre un error al consultar la base de datos.
     */
    public BigDecimal calcularBalanceNetoPorRango(LocalDate desde, LocalDate hasta) throws SQLException {
        BigDecimal ingresos = calcularIngresosVentasPorRango(desde, hasta);
        BigDecimal egresos = calcularEgresosPorRango(desde, hasta);
        return ingresos.subtract(egresos);
    }

    /**
     * Verifica que las fechas límite de una consulta por período no sean nulas ni estén invertidas.
     *
     * @param desde Fecha inicial.
     * @param hasta Fecha final.
     * @throws IllegalArgumentException Si alguna fecha es {@code null} o {@code desde} es posterior a {@code hasta}.
     */
    private void validarRangoFechas(LocalDate desde, LocalDate hasta) {
        if (desde == null || hasta == null) {
            throw new IllegalArgumentException("Las fechas desde y hasta son obligatorias.");
        }
        if (desde.isAfter(hasta)) {
            throw new IllegalArgumentException("La fecha desde no puede ser posterior a la fecha hasta.");
        }
    }
}