package com.example.dao;

import com.example.model.Cliente;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ClienteDAOImpl implements ClienteDAO {

    @Override
    public List<Cliente> listarTodos() throws SQLException {
        List<Cliente> lista = new ArrayList<>();
        String sql = "SELECT RUT, NOMBRE_COMPLETO, TELEFONO FROM T_CLIENTE ORDER BY NOMBRE_COMPLETO ASC";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(new Cliente(
                        rs.getString("RUT"),
                        rs.getString("NOMBRE_COMPLETO"),
                        rs.getString("TELEFONO")
                ));
            }
        }
        return lista;
    }

    @Override
    public Optional<Cliente> buscarPorRut(String rut) throws SQLException {
        String sql = "SELECT RUT, NOMBRE_COMPLETO, TELEFONO FROM T_CLIENTE WHERE UPPER(RUT) = UPPER(?)";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, rut.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new Cliente(
                            rs.getString("RUT"),
                            rs.getString("NOMBRE_COMPLETO"),
                            rs.getString("TELEFONO")
                    ));
                }
            }
        }
        return Optional.empty();
    }

    @Override
    public boolean guardar(Cliente cliente) throws SQLException {
        String sql = "INSERT INTO T_CLIENTE (RUT, NOMBRE_COMPLETO, TELEFONO) VALUES (?, ?, ?)";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombreCompleto());
            ps.setString(3, cliente.getTelefono());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean actualizar(Cliente cliente) throws SQLException {
        String sql = "UPDATE T_CLIENTE SET NOMBRE_COMPLETO = ?, TELEFONO = ? WHERE UPPER(RUT) = UPPER(?)";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cliente.getNombreCompleto());
            ps.setString(2, cliente.getTelefono());
            ps.setString(3, cliente.getRut());
            return ps.executeUpdate() > 0;
        }
    }
}
