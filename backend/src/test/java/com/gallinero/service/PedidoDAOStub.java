package com.gallinero.service;

import com.gallinero.model.Pedido;
import com.gallinero.repository.PedidoDAO;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Implementación en memoria de {@link PedidoDAO} para pruebas unitarias.
 */
public class PedidoDAOStub implements PedidoDAO {

    private final Map<Integer, List<Pedido>> pedidosPorUsuario = new HashMap<Integer, List<Pedido>>();
    private int secuenciaId = 1;

    @Override
    public void insertarPedido(int idUsuario, Pedido pedido) throws SQLException {
        guardarPedido(idUsuario, pedido);
    }

    @Override
    public Optional<Pedido> buscarPorId(int idUsuario, int idPedido) throws SQLException {
        List<Pedido> pedidos = obtenerPedidos(idUsuario);
        for (int i = 0; i < pedidos.size(); i++) {
            Pedido pedido = pedidos.get(i);
            if (pedido.getIdPedido() == idPedido) {
                return Optional.of(copiarPedido(pedido));
            }
        }
        return Optional.empty();
    }

    @Override
    public List<Pedido> listarTodos(int idUsuario) throws SQLException {
        List<Pedido> pedidos = obtenerPedidos(idUsuario);
        List<Pedido> resultado = new ArrayList<Pedido>();
        for (int i = 0; i < pedidos.size(); i++) {
            resultado.add(copiarPedido(pedidos.get(i)));
        }
        return resultado;
    }

    @Override
    public List<Pedido> listarPorEstado(int idUsuario, String estado) throws SQLException {
        List<Pedido> pedidos = obtenerPedidos(idUsuario);
        List<Pedido> resultado = new ArrayList<Pedido>();
        for (int i = 0; i < pedidos.size(); i++) {
            Pedido pedido = pedidos.get(i);
            if (pedido.getEstado() != null && pedido.getEstado().equals(estado)) {
                resultado.add(copiarPedido(pedido));
            }
        }
        return resultado;
    }

    @Override
    public List<Pedido> listarPorRangoFechas(int idUsuario, LocalDate fechaDesde, LocalDate fechaHasta) throws SQLException {
        List<Pedido> pedidos = obtenerPedidos(idUsuario);
        List<Pedido> resultado = new ArrayList<Pedido>();
        for (int i = 0; i < pedidos.size(); i++) {
            Pedido pedido = pedidos.get(i);
            LocalDate fecha = pedido.getFechaPedido();
            boolean desdeOk = !fecha.isBefore(fechaDesde);
            boolean hastaOk = !fecha.isAfter(fechaHasta);
            if (desdeOk && hastaOk) {
                resultado.add(copiarPedido(pedido));
            }
        }
        return resultado;
    }

    @Override
    public boolean actualizarEstado(int idUsuario, int idPedido, String estado) throws SQLException {
        List<Pedido> pedidos = obtenerPedidos(idUsuario);
        for (int i = 0; i < pedidos.size(); i++) {
            Pedido pedido = pedidos.get(i);
            if (pedido.getIdPedido() == idPedido) {
                pedido.setEstado(estado);
                return true;
            }
        }
        return false;
    }

    @Override
    public void actualizar(int idUsuario, Pedido pedido) throws SQLException {
        List<Pedido> pedidos = obtenerPedidos(idUsuario);
        for (int i = 0; i < pedidos.size(); i++) {
            Pedido guardado = pedidos.get(i);
            if (guardado.getIdPedido() == pedido.getIdPedido()) {
                guardado.setFechaPedido(pedido.getFechaPedido());
                guardado.setCantidadMaples(pedido.getCantidadMaples());
                guardado.setTipoMaplePedido(pedido.getTipoMaplePedido());
                guardado.setPrecioPorMaple(pedido.getPrecioPorMaple());
                guardado.setCliente(pedido.getCliente());
                guardado.setEstado(pedido.getEstado());
                return;
            }
        }
        throw new IllegalArgumentException("No existe un pedido registrado con el ID: " + pedido.getIdPedido());
    }

    public void agregarPedido(int idUsuario, Pedido pedido) {
        guardarPedido(idUsuario, pedido);
    }

    private void guardarPedido(int idUsuario, Pedido pedido) {
        Pedido copia = copiarPedido(pedido);
        if (copia.getIdPedido() <= 0) {
            copia.setIdPedido(secuenciaId);
            secuenciaId = secuenciaId + 1;
            pedido.setIdPedido(copia.getIdPedido());
        }
        obtenerPedidos(idUsuario).add(copia);
    }

    private List<Pedido> obtenerPedidos(int idUsuario) {
        List<Pedido> pedidos = pedidosPorUsuario.get(idUsuario);
        if (pedidos == null) {
            pedidos = new ArrayList<Pedido>();
            pedidosPorUsuario.put(idUsuario, pedidos);
        }
        return pedidos;
    }

    private Pedido copiarPedido(Pedido pedido) {
        if (pedido == null) {
            return null;
        }
        return new Pedido(
                pedido.getIdPedido(),
                pedido.getFechaPedido(),
                pedido.getCantidadMaples(),
                pedido.getTipoMaplePedido(),
                pedido.getPrecioPorMaple(),
                pedido.getCliente(),
                pedido.getEstado()
        );
    }
}
