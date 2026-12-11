package com.example.dao;

import com.example.model.PedidoLavado;
import java.sql.SQLException;
import java.util.List;

public interface PedidoDAO {
    List<PedidoLavado> listarTodos() throws SQLException;
    boolean guardar(PedidoLavado pedido) throws SQLException;
    boolean actualizar(PedidoLavado pedido) throws SQLException;
    boolean actualizarEstado(String codigo, String nuevoEstado) throws SQLException;
    boolean eliminar(String codigo) throws SQLException;
}
