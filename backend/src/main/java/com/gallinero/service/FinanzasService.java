package com.gallinero.service;

import com.gallinero.dto.CompraAlimentoUpdateDTO;
import com.gallinero.dto.GastoGeneralUpdateDTO;
import com.gallinero.dto.PedidoUpdateDTO;
import com.gallinero.model.CompraAlimento;
import com.gallinero.model.GastoGeneral;
import com.gallinero.model.Pedido;
import com.gallinero.model.Vacunacion;
import com.gallinero.repository.CompraAlimentoDAO;
import com.gallinero.repository.GastoGeneralDAO;
import com.gallinero.repository.PedidoDAO;
import com.gallinero.repository.VacunacionDAO;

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
 * gastos generales operativos, vacunaciones y pedidos/ventas de maples de huevos,
 * además de calcular métricas consolidadas de ingresos, egresos, volumen de alimento
 * y balance neto.
 * </p>
 *
 * @see CompraAlimentoDAO
 * @see GastoGeneralDAO
 * @see VacunacionDAO
 * @see PedidoDAO
 */
public class FinanzasService {

    private static final Set<String> TIPOS_MAPLE_VALIDOS = Set.of(
            "prepostura", "medianito", "mediano", "grande", "extra", "jumbo"
    );

    private static final Set<String> ESTADOS_PEDIDO_VALIDOS = Set.of(
            Pedido.ESTADO_PENDIENTE, Pedido.ESTADO_ENTREGADO, Pedido.ESTADO_VENDIDO
    );

    private final CompraAlimentoDAO compraAlimentoDAO;
    private final GastoGeneralDAO gastoGeneralDAO;
    private final VacunacionDAO vacunacionDAO;
    private final PedidoDAO pedidoDAO;

    /**
     * Construye el servicio financiero inyectando las dependencias de acceso a datos requeridas.
     *
     * @param compraAlimentoDAO DAO para la persistencia de compras de alimento.
     * @param gastoGeneralDAO   DAO para la persistencia de gastos generales.
     * @param vacunacionDAO     DAO para la consulta de vacunaciones y sus costos.
     * @param pedidoDAO         DAO para la persistencia de pedidos y ventas.
     * @throws NullPointerException Si alguno de los DAOs proporcionados es {@code null}.
     */
    public FinanzasService(CompraAlimentoDAO compraAlimentoDAO, GastoGeneralDAO gastoGeneralDAO,
                           VacunacionDAO vacunacionDAO, PedidoDAO pedidoDAO){
        this.compraAlimentoDAO = Objects.requireNonNull(compraAlimentoDAO, "compraAlimentoDAO no puede ser nulo");
        this.gastoGeneralDAO = Objects.requireNonNull(gastoGeneralDAO, "gastoGeneralDAO no puede ser nulo");
        this.vacunacionDAO = Objects.requireNonNull(vacunacionDAO, "vacunacionDAO no puede ser nulo");
        this.pedidoDAO = Objects.requireNonNull(pedidoDAO, "pedidoDAO no puede ser nulo");
    }

    // =========================================================================
    // 1. GESTIÓN DE COMPRAS DE ALIMENTO
    // =========================================================================

    /**
     * Valida y registra una nueva compra de alimento balanceado.
     *
     * @param idUsuario Identificador del usuario propietario de la compra.
     * @param compra Entidad {@link CompraAlimento} a registrar.
     * @throws IllegalArgumentException Si los datos obligatorios son nulos o los valores numéricos son inválidos.
     * @throws SQLException             Si ocurre un error en la capa de persistencia.
     */
    public void registrarCompraAlimento(int idUsuario, CompraAlimento compra) throws SQLException {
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

        compraAlimentoDAO.insertarCompra(idUsuario, compra);
    }

    /**
     * Aplica una actualización parcial a una compra de alimento existente.
     *
     * @param idUsuario Identificador del usuario propietario de la compra.
     * @param idCompra Identificador único de la compra a modificar.
     * @param dto      Campos a actualizar. Solo se aplican los valores no nulos.
     * @return La compra con los valores ya actualizados.
     * @throws IllegalArgumentException Si el identificador es inválido, la compra no existe o los datos finales no son válidos.
     * @throws SQLException             Si ocurre un error en la capa de persistencia.
     */
    public CompraAlimento actualizarCompraAlimento(int idUsuario, int idCompra, CompraAlimentoUpdateDTO dto) throws SQLException {
        if (idCompra <= 0) {
            throw new IllegalArgumentException("El identificador de la compra debe ser mayor a cero");
        }
        if (dto == null) {
            throw new IllegalArgumentException("Los datos de actualización de la compra son obligatorios");
        }

        Optional<CompraAlimento> compraOpcional = compraAlimentoDAO.buscarPorId(idUsuario, idCompra);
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

        compraAlimentoDAO.actualizar(idUsuario, compra);
        return compra;
    }

    /**
     * Obtiene el listado completo de compras de alimento registradas.
     *
     * @param idUsuario Identificador del usuario propietario de las compras.
     * @return Lista de {@link CompraAlimento}.
     * @throws SQLException Si ocurre un error al consultar la base de datos.
     */
    public List<CompraAlimento> listarComprasAlimento(int idUsuario) throws SQLException {
       return compraAlimentoDAO.listarTodas(idUsuario);
    }

    /**
     * Lista las compras de alimento efectuadas dentro de un rango de fechas inclusivo.
     *
     * @param idUsuario Identificador del usuario propietario de las compras.
     * @param desde Fecha inicial del período (inclusive).
     * @param hasta Fecha final del período (inclusive).
     * @return Lista de {@link CompraAlimento} dentro del período.
     * @throws IllegalArgumentException Si alguna fecha es nula o {@code desde} es posterior a {@code hasta}.
     * @throws SQLException             Si ocurre un error al consultar la base de datos.
     */
    public List<CompraAlimento> listarComprasAlimentoPorRango(int idUsuario, LocalDate desde, LocalDate hasta) throws SQLException {
        validarRangoFechas(desde, hasta);
        return compraAlimentoDAO.listarPorRangoFechas(idUsuario, desde, hasta);
    }

    // =========================================================================
    // 2. GESTIÓN DE GASTOS GENERALES
    // =========================================================================

    /**
     * Valida y registra un nuevo gasto general operativo.
     *
     * @param idUsuario Identificador del usuario propietario del gasto.
     * @param gasto Entidad {@link GastoGeneral} a registrar.
     * @throws IllegalArgumentException Si la fecha, descripción o monto son inválidos.
     * @throws SQLException             Si ocurre un error en la capa de persistencia.
     */
    public void registrarGastoGeneral(int idUsuario, GastoGeneral gasto) throws SQLException {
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

        gastoGeneralDAO.insertarGasto(idUsuario, gasto);
    }

    /**
     * Aplica una actualización parcial a un gasto general existente.
     *
     * @param idUsuario Identificador del usuario propietario del gasto.
     * @param idGasto Identificador único del gasto a modificar.
     * @param dto     Campos a actualizar. Solo se aplican los valores no nulos.
     * @return El gasto con los valores ya actualizados.
     * @throws IllegalArgumentException Si el identificador es inválido, el gasto no existe o los datos finales no son válidos.
     * @throws SQLException             Si ocurre un error en la capa de persistencia.
     */
    public GastoGeneral actualizarGastoGeneral(int idUsuario, int idGasto, GastoGeneralUpdateDTO dto) throws SQLException {
        if (idGasto <= 0) {
            throw new IllegalArgumentException("El identificador del gasto debe ser mayor a cero");
        }
        if (dto == null) {
            throw new IllegalArgumentException("Los datos de actualización del gasto son obligatorios");
        }

        Optional<GastoGeneral> gastoOpcional = gastoGeneralDAO.buscarPorId(idUsuario, idGasto);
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

        gastoGeneralDAO.actualizar(idUsuario, gasto);
        return gasto;
    }

    /**
     * Obtiene el listado completo de gastos generales registrados.
     *
     * @param idUsuario Identificador del usuario propietario de los gastos.
     * @return Lista de {@link GastoGeneral}.
     * @throws SQLException Si ocurre un error al consultar la base de datos.
     */
    public List<GastoGeneral> listarGastosGenerales(int idUsuario) throws SQLException {
        return gastoGeneralDAO.listarTodos(idUsuario);
    }

    /**
     * Lista los gastos generales ocurridos dentro de un rango de fechas inclusivo.
     *
     * @param idUsuario Identificador del usuario propietario de los gastos.
     * @param desde Fecha inicial del período (inclusive).
     * @param hasta Fecha final del período (inclusive).
     * @return Lista de {@link GastoGeneral} dentro del período.
     * @throws IllegalArgumentException Si alguna fecha es nula o {@code desde} es posterior a {@code hasta}.
     * @throws SQLException             Si ocurre un error al consultar la base de datos.
     */
    public List<GastoGeneral> listarGastosGeneralesPorRango(int idUsuario, LocalDate desde, LocalDate hasta) throws SQLException {
        validarRangoFechas(desde, hasta);
        return gastoGeneralDAO.listarPorRangoFechas(idUsuario, desde, hasta);
    }

    // =========================================================================
    // 3. GESTIÓN DE PEDIDOS Y VENTAS
    // =========================================================================

    /**
     * Valida y registra un nuevo pedido de maples de huevos.
     *
     * @param idUsuario Identificador del usuario propietario del pedido.
     * @param pedido Entidad {@link Pedido} a registrar.
     * @throws IllegalArgumentException Si algún campo obligatorio es inválido o el tipo de maple no pertenece al dominio.
     * @throws SQLException             Si ocurre un error en la capa de persistencia.
     */
    public void registrarPedido(int idUsuario, Pedido pedido) throws SQLException {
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

        String estado = pedido.getEstado();
        if (estado == null || estado.trim().isEmpty()) {
            pedido.setEstado(Pedido.ESTADO_PENDIENTE);
        } else {
            pedido.setEstado(normalizarEstado(estado));
        }

        pedido.setTipoMaplePedido(pedido.getTipoMaplePedido().toLowerCase());
        pedidoDAO.insertarPedido(idUsuario, pedido);
    }

    /**
     * Aplica una actualización parcial a un pedido existente.
     *
     * @param idUsuario Identificador del usuario propietario del pedido.
     * @param idPedido Identificador único del pedido a modificar.
     * @param dto      Campos a actualizar. Solo se aplican los valores no nulos.
     * @return El pedido con los valores ya actualizados.
     * @throws IllegalArgumentException Si el identificador es inválido, el pedido no existe o los datos finales no son válidos.
     * @throws SQLException             Si ocurre un error en la capa de persistencia.
     */
    public Pedido actualizarPedido(int idUsuario, int idPedido, PedidoUpdateDTO dto) throws SQLException {
        if (idPedido <= 0) {
            throw new IllegalArgumentException("El identificador del pedido debe ser mayor a cero");
        }
        if (dto == null) {
            throw new IllegalArgumentException("Los datos de actualización del pedido son obligatorios");
        }

        Optional<Pedido> pedidoOpcional = pedidoDAO.buscarPorId(idUsuario, idPedido);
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
        if (dto.getEstado() != null) {
            if (dto.getEstado().trim().isEmpty()) {
                throw new IllegalArgumentException("El estado del pedido no puede ser vacío");
            }
            pedido.setEstado(normalizarEstado(dto.getEstado()));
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
        pedidoDAO.actualizar(idUsuario, pedido);
        return pedido;
    }

    /**
     * Confirma la entrega y cobro de un pedido pendiente, marcándolo como vendido.
     *
     * @param idUsuario Identificador del usuario propietario del pedido.
     * @param idPedido Identificador único del pedido.
     * @throws IllegalArgumentException Si el ID es inválido o el pedido no existe.
     * @throws IllegalStateException    Si el pedido ya se encontraba marcado como vendido.
     * @throws SQLException             Si ocurre un error en la capa de persistencia.
     */
    public void confirmarVentaPedido(int idUsuario, int idPedido) throws SQLException {
        if(idPedido <= 0){
            throw new IllegalArgumentException("El identificador del pedido debe ser mayor a cero");
        }
        
        Optional<Pedido> optionalPedido = pedidoDAO.buscarPorId(idUsuario, idPedido);
        if(optionalPedido.isEmpty()){
            throw new IllegalArgumentException("No existe un pedido registrado con el ID: " + idPedido);
        }

        Pedido pedido = optionalPedido.get();
        if (Pedido.ESTADO_VENDIDO.equals(pedido.getEstado())) {
            throw new IllegalStateException("El pedido con ID " + idPedido + " ya se encuentra marcado como vendido");
        }

        boolean actualizado = pedidoDAO.actualizarEstado(idUsuario, idPedido, Pedido.ESTADO_VENDIDO);
        if (!actualizado) {
            throw new IllegalStateException("No se pudo confirmar la venta del pedido con ID: " + idPedido);
        }
    }

    /**
     * Obtiene el listado completo de pedidos registrados.
     *
     * @param idUsuario Identificador del usuario propietario de los pedidos.
     * @return Lista de {@link Pedido}.
     * @throws SQLException Si ocurre un error al consultar la base de datos.
     */
    public List<Pedido> listarPedidos(int idUsuario) throws SQLException {
        return pedidoDAO.listarTodos(idUsuario);
    }

    /**
     * Obtiene los pedidos que aún se encuentran pendientes de entrega.
     *
     * @param idUsuario Identificador del usuario propietario de los pedidos.
     * @return Lista de {@link Pedido} con estado {@code PENDIENTE}.
     * @throws SQLException Si ocurre un error al consultar la base de datos.
     */
    public List<Pedido> listarPedidosPendientes(int idUsuario) throws SQLException {
        return pedidoDAO.listarPorEstado(idUsuario, Pedido.ESTADO_PENDIENTE);
    }

    /**
     * Obtiene los pedidos que ya fueron concretados y cobrados.
     *
     * @param idUsuario Identificador del usuario propietario de los pedidos.
     * @return Lista de {@link Pedido} con estado {@code VENDIDO}.
     * @throws SQLException Si ocurre un error al consultar la base de datos.
     */
    public List<Pedido> listarPedidosVendidos(int idUsuario) throws SQLException {
        return pedidoDAO.listarPorEstado(idUsuario, Pedido.ESTADO_VENDIDO);
    }

    /**
     * Lista los pedidos cuya fecha pactada se encuentra dentro de un rango de fechas inclusivo.
     *
     * @param idUsuario Identificador del usuario propietario de los pedidos.
     * @param desde Fecha inicial del período (inclusive).
     * @param hasta Fecha final del período (inclusive).
     * @return Lista de {@link Pedido} dentro del período.
     * @throws IllegalArgumentException Si alguna fecha es nula o {@code desde} es posterior a {@code hasta}.
     * @throws SQLException             Si ocurre un error al consultar la base de datos.
     */
    public List<Pedido> listarPedidosPorRango(int idUsuario, LocalDate desde, LocalDate hasta) throws SQLException {
        validarRangoFechas(desde, hasta);
        return pedidoDAO.listarPorRangoFechas(idUsuario, desde, hasta);
    }

    // =========================================================================
    // 4. CÁLCULOS Y REPORTES FINANCIEROS
    // =========================================================================

    /**
     * Calcula el gasto total histórico acumulado en compras de alimento balanceado.
     *
     * @param idUsuario Identificador del usuario propietario de las compras.
     * @return Importe total gastado en alimento.
     * @throws SQLException Si ocurre un error al consultar la base de datos.
     */
    public BigDecimal calcularTotalEgresosAlimento(int idUsuario) throws SQLException {
        List<CompraAlimento> gastoAlimentos = compraAlimentoDAO.listarTodas(idUsuario);
        BigDecimal monto = BigDecimal.ZERO;

        for (CompraAlimento compra : gastoAlimentos) {
            monto = monto.add(compra.calcularPrecioTotal());
        }

        return monto;
    }

    /**
     * Calcula el gasto acumulado en compras de alimento balanceado dentro de un período.
     *
     * @param idUsuario Identificador del usuario propietario de las compras.
     * @param desde Fecha inicial del período (inclusive).
     * @param hasta Fecha final del período (inclusive).
     * @return Importe gastado en alimento durante el período.
     * @throws IllegalArgumentException Si el rango de fechas es inválido.
     * @throws SQLException             Si ocurre un error al consultar la base de datos.
     */
    public BigDecimal calcularEgresosAlimentoPorRango(int idUsuario, LocalDate desde, LocalDate hasta) throws SQLException {
        validarRangoFechas(desde, hasta);
        List<CompraAlimento> gastoAlimentos = compraAlimentoDAO.listarPorRangoFechas(idUsuario, desde, hasta);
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
     * @param idUsuario Identificador del usuario propietario de las compras.
     * @return Total histórico de kilogramos de alimento comprados.
     * @throws SQLException Si ocurre un error al consultar la base de datos.
     */
    public int calcularTotalKilogramosAlimento(int idUsuario) throws SQLException {
        List<CompraAlimento> compras = compraAlimentoDAO.listarTodas(idUsuario);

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
     * @param idUsuario Identificador del usuario propietario de las compras.
     * @param desde Fecha inicial del período (inclusive).
     * @param hasta Fecha final del período (inclusive).
     * @return Kilogramos de alimento comprados en el período.
     * @throws IllegalArgumentException Si el rango de fechas es inválido.
     * @throws SQLException             Si ocurre un error al consultar la base de datos.
     */
    public int calcularKilogramosAlimentoPorRango(int idUsuario, LocalDate desde, LocalDate hasta) throws SQLException {
        validarRangoFechas(desde, hasta);
        List<CompraAlimento> compras = compraAlimentoDAO.listarPorRangoFechas(idUsuario, desde, hasta);

        int totalKg = 0;
        for (CompraAlimento compra : compras) {
            totalKg += compra.calcularKilogramosTotales();
        }
        return totalKg;
    }

    /**
     * Calcula el gasto total histórico acumulado en gastos generales operativos.
     *
     * @param idUsuario Identificador del usuario propietario de los gastos.
     * @return Importe total de gastos generales.
     * @throws SQLException Si ocurre un error al consultar la base de datos.
     */
    public BigDecimal calcularTotalGastosGenerales(int idUsuario) throws SQLException {
        List<GastoGeneral> gastoGenerales = gastoGeneralDAO.listarTodos(idUsuario);
        BigDecimal monto = BigDecimal.ZERO;

        for (GastoGeneral gasto : gastoGenerales) {
            monto = monto.add(gasto.getMonto());
        }

        return monto;
    }

    /**
     * Calcula el gasto acumulado en gastos generales operativos dentro de un período.
     *
     * @param idUsuario Identificador del usuario propietario de los gastos.
     * @param desde Fecha inicial del período (inclusive).
     * @param hasta Fecha final del período (inclusive).
     * @return Importe de gastos generales en el período.
     * @throws IllegalArgumentException Si el rango de fechas es inválido.
     * @throws SQLException             Si ocurre un error al consultar la base de datos.
     */
    public BigDecimal calcularGastosGeneralesPorRango(int idUsuario, LocalDate desde, LocalDate hasta) throws SQLException {
        validarRangoFechas(desde, hasta);
        List<GastoGeneral> gastoGenerales = gastoGeneralDAO.listarPorRangoFechas(idUsuario, desde, hasta);
        BigDecimal monto = BigDecimal.ZERO;

        for (GastoGeneral gasto : gastoGenerales) {
            monto = monto.add(gasto.getMonto());
        }

        return monto;
    }

    /**
     * Calcula el gasto total histórico acumulado en vacunaciones aplicadas.
     *
     * @param idUsuario Identificador del usuario propietario de las vacunaciones.
     * @return Importe total gastado en vacunaciones.
     * @throws SQLException Si ocurre un error al consultar la base de datos.
     */
    public BigDecimal calcularTotalEgresosVacunacion(int idUsuario) throws SQLException {
        List<Vacunacion> vacunaciones = vacunacionDAO.listarTodas(idUsuario);
        return sumarMontoVacunaciones(vacunaciones);
    }

    /**
     * Calcula el gasto acumulado en vacunaciones aplicadas dentro de un período.
     *
     * @param idUsuario Identificador del usuario propietario de las vacunaciones.
     * @param desde Fecha inicial del período (inclusive).
     * @param hasta Fecha final del período (inclusive).
     * @return Importe gastado en vacunaciones durante el período.
     * @throws IllegalArgumentException Si el rango de fechas es inválido.
     * @throws SQLException             Si ocurre un error al consultar la base de datos.
     */
    public BigDecimal calcularEgresosVacunacionPorRango(int idUsuario, LocalDate desde, LocalDate hasta) throws SQLException {
        validarRangoFechas(desde, hasta);
        List<Vacunacion> vacunaciones = vacunacionDAO.listarPorRangoFechas(idUsuario, desde, hasta);
        return sumarMontoVacunaciones(vacunaciones);
    }

    /**
     * Suma los montos de una lista de vacunaciones, tratando los montos nulos como cero.
     *
     * @param vacunaciones Vacunaciones a sumar.
     * @return Suma de los montos.
     */
    private BigDecimal sumarMontoVacunaciones(List<Vacunacion> vacunaciones) {
        BigDecimal monto = BigDecimal.ZERO;
        for (Vacunacion vacunacion : vacunaciones) {
            if (vacunacion.getMonto() != null) {
                monto = monto.add(vacunacion.getMonto());
            }
        }
        return monto;
    }

    /**
     * Calcula los egresos totales históricos del establecimiento (alimento + gastos generales + vacunación).
     *
     * @param idUsuario Identificador del usuario propietario de los egresos.
     * @return Suma total de egresos históricos.
     * @throws SQLException Si ocurre un error al consultar la base de datos.
     */
    public BigDecimal calcularTotalEgresos(int idUsuario) throws SQLException {
        BigDecimal gastosAlimentos = calcularTotalEgresosAlimento(idUsuario);
        BigDecimal gastosGenerales = calcularTotalGastosGenerales(idUsuario);
        BigDecimal gastosVacunacion = calcularTotalEgresosVacunacion(idUsuario);
        return gastosAlimentos.add(gastosGenerales).add(gastosVacunacion);
    }

    /**
     * Calcula los egresos del establecimiento (alimento + gastos generales + vacunación) dentro de un período.
     *
     * @param idUsuario Identificador del usuario propietario de los egresos.
     * @param desde Fecha inicial del período (inclusive).
     * @param hasta Fecha final del período (inclusive).
     * @return Suma de egresos del período.
     * @throws IllegalArgumentException Si el rango de fechas es inválido.
     * @throws SQLException             Si ocurre un error al consultar la base de datos.
     */
    public BigDecimal calcularEgresosPorRango(int idUsuario, LocalDate desde, LocalDate hasta) throws SQLException {
        BigDecimal gastosAlimentos = calcularEgresosAlimentoPorRango(idUsuario, desde, hasta);
        BigDecimal gastosGenerales = calcularGastosGeneralesPorRango(idUsuario, desde, hasta);
        BigDecimal gastosVacunacion = calcularEgresosVacunacionPorRango(idUsuario, desde, hasta);
        return gastosAlimentos.add(gastosGenerales).add(gastosVacunacion);
    }

    /**
     * Calcula los ingresos reales históricos por ventas de maples concretadas ({@code estado == VENDIDO}).
     * Los pedidos pendientes o entregados no se contabilizan como ingreso efectivo.
     *
     * @param idUsuario Identificador del usuario propietario de las ventas.
     * @return Importe total ingresado por pedidos vendidos.
     * @throws SQLException Si ocurre un error al consultar la base de datos.
     */
    public BigDecimal calcularTotalIngresosVentas(int idUsuario) throws SQLException {
        List<Pedido> pedidos = pedidoDAO.listarTodos(idUsuario);
        BigDecimal monto = BigDecimal.ZERO;

        for (Pedido pedido : pedidos) {
            if (Pedido.ESTADO_VENDIDO.equals(pedido.getEstado())) {
                monto = monto.add(pedido.calcularTotal());
            }
        }
        return monto;
    }

    /**
     * Calcula los ingresos reales por ventas de maples concretadas ({@code estado == VENDIDO})
     * dentro de un período. Los pedidos pendientes o entregados no se contabilizan como ingreso efectivo.
     *
     * @param idUsuario Identificador del usuario propietario de las ventas.
     * @param desde Fecha inicial del período (inclusive).
     * @param hasta Fecha final del período (inclusive).
     * @return Importe ingresado por pedidos vendidos en el período.
     * @throws IllegalArgumentException Si el rango de fechas es inválido.
     * @throws SQLException             Si ocurre un error al consultar la base de datos.
     */
    public BigDecimal calcularIngresosVentasPorRango(int idUsuario, LocalDate desde, LocalDate hasta) throws SQLException {
        validarRangoFechas(desde, hasta);
        List<Pedido> pedidos = pedidoDAO.listarPorRangoFechas(idUsuario, desde, hasta);
        BigDecimal monto = BigDecimal.ZERO;

        for (Pedido pedido : pedidos) {
            if (Pedido.ESTADO_VENDIDO.equals(pedido.getEstado())) {
                monto = monto.add(pedido.calcularTotal());
            }
        }
        return monto;
    }

    /**
     * Calcula el balance neto histórico (ingresos por ventas cobradas menos egresos totales).
     *
     * @param idUsuario Identificador del usuario propietario del balance.
     * @return Resultado neto histórico (positivo indica ganancia; negativo indica pérdida).
     * @throws SQLException Si ocurre un error al consultar la base de datos.
     */
    public BigDecimal calcularBalanceNetoHistorico(int idUsuario) throws SQLException {
        BigDecimal ingresos = calcularTotalIngresosVentas(idUsuario);
        BigDecimal egresos = calcularTotalEgresos(idUsuario);
        return ingresos.subtract(egresos);
    }

    /**
     * Calcula el balance neto (ingresos por ventas cobradas menos egresos totales) en un período.
     *
     * @param idUsuario Identificador del usuario propietario del balance.
     * @param desde Fecha inicial del período (inclusive).
     * @param hasta Fecha final del período (inclusive).
     * @return Resultado neto del período (positivo indica ganancia; negativo indica pérdida).
     * @throws IllegalArgumentException Si el rango de fechas es inválido.
     * @throws SQLException             Si ocurre un error al consultar la base de datos.
     */
    public BigDecimal calcularBalanceNetoPorRango(int idUsuario, LocalDate desde, LocalDate hasta) throws SQLException {
        BigDecimal ingresos = calcularIngresosVentasPorRango(idUsuario, desde, hasta);
        BigDecimal egresos = calcularEgresosPorRango(idUsuario, desde, hasta);
        return ingresos.subtract(egresos);
    }

    /**
     * Normaliza el estado de un pedido a mayúsculas y valida que pertenezca al dominio.
     *
     * @param estado Estado recibido.
     * @return Estado normalizado.
     * @throws IllegalArgumentException Si el estado no es uno de los permitidos.
     */
    private String normalizarEstado(String estado) {
        String estadoNormalizado = estado.trim().toUpperCase();
        if (!ESTADOS_PEDIDO_VALIDOS.contains(estadoNormalizado)) {
            throw new IllegalArgumentException("Estado de pedido inválido. Valores permitidos: PENDIENTE, ENTREGADO, VENDIDO");
        }
        return estadoNormalizado;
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