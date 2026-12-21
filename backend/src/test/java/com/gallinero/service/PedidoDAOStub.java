package com.gallinero.service;

import com.gallinero.model.Pedido;
import com.gallinero.repository.PedidoDAO;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementación en memoria de {@link PedidoDAO} para pruebas unitarias.
 */
public class PedidoDAOStub implements PedidoDAO {

    private final List<Pedido> pedidos = new ArrayList<Pedido>();
    private int secuenciaId = 1;

    @Override
    public void insertarPedido(Pedido pedido) throws SQLException {
        Pedido copia = copiarPedido(pedido);
        if (copia.getIdPedido() <= 0) {
            copia.setIdPedido(secuenciaId);
            secuenciaId = secuenciaId + 1;
            pedido.setIdPedido(copia.getIdPedido());
        }
        pedidos.add(copia);
    }

    @Override
    public Optional<Pedido> buscarPorId(int idPedido) throws SQLException {
        for (int i = 0; i < pedidos.size(); i++) {
            Pedido pedido = pedidos.get(i);
            if (pedido.getIdPedido() == idPedido) {
                return Optional.of(copiarPedido(pedido));
            }
        }
        return Optional.empty();
    }

    @Override
    public List<Pedido> listarTodos() throws SQLException {
        List<Pedido> resultado = new ArrayList<Pedido>();
        for (int i = 0; i < pedidos.size(); i++) {
            resultado.add(copiarPedido(pedidos.get(i)));
        }
        return resultado;
    }

    @Override
    public List<Pedido> listarPorEstado(boolean vendido) throws SQLException {
        List<Pedido> resultado = new ArrayList<Pedido>();
        for (int i = 0; i < pedidos.size(); i++) {
            Pedido pedido = pedidos.get(i);
            if (pedido.isVendido() == vendido) {
                resultado.add(copiarPedido(pedido));
            }
        }
        return resultado;
    }

    @Override
    public List<Pedido> listarPorRangoFechas(LocalDate fechaDesde, LocalDate fechaHasta) throws SQLException {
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
    public boolean marcarComoVendido(int idPedido) throws SQLException {
        for (int i = 0; i < pedidos.size(); i++) {
            Pedido pedido = pedidos.get(i);
            if (pedido.getIdPedido() == idPedido) {
                pedido.setVendido(true);
                return true;
            }
        }
        return false;
    }

    @Override
    public void actualizar(Pedido pedido) throws SQLException {
        for (int i = 0; i < pedidos.size(); i++) {
            Pedido guardado = pedidos.get(i);
            if (guardado.getIdPedido() == pedido.getIdPedido()) {
                guardado.setFechaPedido(pedido.getFechaPedido());
                guardado.setCantidadMaples(pedido.getCantidadMaples());
                guardado.setTipoMaplePedido(pedido.getTipoMaplePedido());
                guardado.setPrecioPorMaple(pedido.getPrecioPorMaple());
                guardado.setCliente(pedido.getCliente());
                guardado.setVendido(pedido.isVendido());
                return;
            }
        }
        throw new IllegalArgumentException("No existe un pedido registrado con el ID: " + pedido.getIdPedido());
    }

    public void agregarPedido(Pedido pedido) {
        Pedido copia = copiarPedido(pedido);
        if (copia.getIdPedido() <= 0) {
            copia.setIdPedido(secuenciaId);
            secuenciaId = secuenciaId + 1;
        }
        pedidos.add(copia);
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
                pedido.isVendido()
        );
    }
}
