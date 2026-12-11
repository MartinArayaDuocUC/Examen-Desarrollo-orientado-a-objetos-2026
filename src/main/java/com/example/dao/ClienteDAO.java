package com.example.dao;

import com.example.model.Cliente;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface ClienteDAO {
    List<Cliente> listarTodos() throws SQLException;
    Optional<Cliente> buscarPorRut(String rut) throws SQLException;
    boolean guardar(Cliente cliente) throws SQLException;
    boolean actualizar(Cliente cliente) throws SQLException;
}
