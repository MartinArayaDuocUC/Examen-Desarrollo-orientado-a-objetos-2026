package com.example.repository;

import com.example.dao.ClienteDAO;
import com.example.dao.ClienteDAOImpl;
import com.example.dao.PedidoDAO;
import com.example.model.*;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class PedidoRepository {
    public static final int MAX_PEDIDOS_POR_CLIENTE = 5;
    public static final int MAX_ACTIVOS_LAVADO_NORMAL = 10;
    public static final int MAX_ACTIVOS_LAVADO_SECO = 6;
    public static final int MIN_PEDIDOS_DESCUENTO = 3;

    private final PedidoDAO pedidoDAO;
    private final ClienteDAO clienteDAO;

    public PedidoRepository(PedidoDAO pedidoDAO) {
        this(pedidoDAO, new ClienteDAOImpl());
    }

    public PedidoRepository(PedidoDAO pedidoDAO, ClienteDAO clienteDAO) {
        this.pedidoDAO = pedidoDAO;
        this.clienteDAO = clienteDAO;
    }

    public List<PedidoLavado> obtenerTodos() throws SQLException {
        List<PedidoLavado> pedidos = pedidoDAO.listarTodos();
        recalcularDescuentos(pedidos);
        return pedidos;
    }

    public List<Cliente> listarClientes() throws SQLException {
        return clienteDAO.listarTodos();
    }

    public void registrarCliente(Cliente cliente) throws SQLException {
        if (clienteDAO.buscarPorRut(cliente.getRut()).isPresent()) {
            throw new IllegalArgumentException("Ya existe un cliente registrado con el RUT " + cliente.getRut() + ".");
        }
        boolean guardado = clienteDAO.guardar(cliente);
        if (!guardado) {
            throw new SQLException("No se guardo ninguna fila al registrar el cliente.");
        }
    }

    public void registrarPedido(PedidoLavado nuevo) throws SQLException {
        List<PedidoLavado> existentes = pedidoDAO.listarTodos();

        boolean codigoRepetido = existentes.stream()
                .anyMatch(p -> p.getCodigo().equalsIgnoreCase(nuevo.getCodigo()));
        if (codigoRepetido) {
            throw new IllegalArgumentException("Ya existe un pedido registrado con el codigo " + nuevo.getCodigo() + ".");
        }

        long pedidosCliente = existentes.stream()
                .filter(p -> p.getCliente().getRut().equalsIgnoreCase(nuevo.getCliente().getRut()))
                .count();
        if (pedidosCliente >= MAX_PEDIDOS_POR_CLIENTE) {
            throw new IllegalStateException("El cliente " + nuevo.getCliente().getNombreCompleto()
                    + " (" + nuevo.getCliente().getRut() + ") ya alcanzo el maximo de "
                    + MAX_PEDIDOS_POR_CLIENTE + " pedidos.");
        }

        validarCapacidadPorTipo(existentes, nuevo, null);

        boolean guardado = pedidoDAO.guardar(nuevo);
        if (!guardado) {
            throw new SQLException("No se afecto ninguna fila al guardar el pedido " + nuevo.getCodigo() + ".");
        }
    }

    public void editarPedido(PedidoLavado editado) throws SQLException {
        List<PedidoLavado> existentes = pedidoDAO.listarTodos();
        PedidoLavado actual = existentes.stream()
                .filter(p -> p.getCodigo().equalsIgnoreCase(editado.getCodigo()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("No se encontro el pedido " + editado.getCodigo() + "."));

        if (actual.esEstadoEntregado()) {
            throw new IllegalStateException("Un pedido en estado Entregado no puede editarse.");
        }

        editado.setEstado(actual.getEstado());

        if (!actual.getCliente().getRut().equalsIgnoreCase(editado.getCliente().getRut())) {
            long pedidosCliente = existentes.stream()
                    .filter(p -> p.getCliente().getRut().equalsIgnoreCase(editado.getCliente().getRut()))
                    .count();
            if (pedidosCliente >= MAX_PEDIDOS_POR_CLIENTE) {
                throw new IllegalStateException("El cliente " + editado.getCliente().getNombreCompleto()
                        + " ya alcanzo el maximo de " + MAX_PEDIDOS_POR_CLIENTE + " pedidos.");
            }
        }

        validarCapacidadPorTipo(existentes, editado, actual.getCodigo());

        boolean actualizado = pedidoDAO.actualizar(editado);
        if (!actualizado) {
            throw new SQLException("No se afecto ninguna fila al actualizar el pedido " + editado.getCodigo() + ".");
        }
    }

    public void avanzarEstado(PedidoLavado pedido) throws SQLException {
        String siguiente = pedido.obtenerSiguienteEstado();
        boolean actualizado = pedidoDAO.actualizarEstado(pedido.getCodigo(), siguiente);
        if (!actualizado) {
            throw new SQLException("No se afecto ninguna fila al cambiar el estado del pedido " + pedido.getCodigo() + ".");
        }
        pedido.setEstado(siguiente);
    }

    public void eliminarPedido(PedidoLavado pedido) throws SQLException {
        if (pedido.esEstadoEntregado()) {
            throw new IllegalStateException("Un pedido en estado Entregado no puede eliminarse.");
        }
        boolean eliminado = pedidoDAO.eliminar(pedido.getCodigo());
        if (!eliminado) {
            throw new SQLException("No se afecto ninguna fila al eliminar el pedido " + pedido.getCodigo() + ".");
        }
    }

    public void recalcularDescuentos(List<PedidoLavado> pedidos) {
        Map<String, Long> conteoPorRut = pedidos.stream()
                .collect(Collectors.groupingBy(
                        p -> p.getCliente().getRut().toUpperCase(),
                        Collectors.counting()
                ));

        for (PedidoLavado p : pedidos) {
            long cantidadCliente = conteoPorRut.getOrDefault(p.getCliente().getRut().toUpperCase(), 0L);
            p.setDescuentoCantidad(cantidadCliente >= MIN_PEDIDOS_DESCUENTO);
        }
    }

    private void validarCapacidadPorTipo(List<PedidoLavado> existentes, PedidoLavado objetivo, String codigoExcluir) {
        long activosMismoTipo = existentes.stream()
                .filter(p -> codigoExcluir == null || !p.getCodigo().equalsIgnoreCase(codigoExcluir))
                .filter(p -> !p.esEstadoEntregado())
                .filter(p -> p.getClass().equals(objetivo.getClass()))
                .count();

        if (objetivo instanceof LavadoNormal && activosMismoTipo >= MAX_ACTIVOS_LAVADO_NORMAL) {
            throw new IllegalStateException("Capacidad maxima alcanzada ("
                    + MAX_ACTIVOS_LAVADO_NORMAL + " pedidos activos de Lavado normal, sin contar Entregados).");
        }
        if (objetivo instanceof LavadoSeco && activosMismoTipo >= MAX_ACTIVOS_LAVADO_SECO) {
            throw new IllegalStateException("Capacidad maxima alcanzada ("
                    + MAX_ACTIVOS_LAVADO_SECO + " pedidos activos de Lavado en seco, sin contar Entregados).");
        }
    }
}
