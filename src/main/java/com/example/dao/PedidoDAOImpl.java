package com.example.dao;

import com.example.model.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PedidoDAOImpl implements PedidoDAO {

    private final ClienteDAO clienteDAO = new ClienteDAOImpl();

    @Override
    public List<PedidoLavado> listarTodos() throws SQLException {
        List<PedidoLavado> lista = new ArrayList<>();
        String sql = """
            SELECT P.CODIGO, P.TIPO_SERVICIO, P.FECHA_INGRESO, P.CANTIDAD_PRENDAS, P.ESTADO,
                   C.RUT, C.NOMBRE_COMPLETO, C.TELEFONO,
                   LN.PESO_KG, LN.TIPO_SECADO,
                   LS.CATEGORIA_PRENDA, LS.TRATAMIENTO_ANTIMANCHAS
            FROM T_PEDIDO_LAVADO P
            INNER JOIN T_CLIENTE C ON P.FK_RUT_CLIENTE = C.RUT
            LEFT JOIN T_LAVADO_NORMAL LN ON P.CODIGO = LN.CODIGO_PEDIDO
            LEFT JOIN T_LAVADO_SECO LS ON P.CODIGO = LS.CODIGO_PEDIDO
            ORDER BY P.CODIGO ASC
            """;

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Cliente cli = new Cliente(
                        rs.getString("RUT"),
                        rs.getString("NOMBRE_COMPLETO"),
                        rs.getString("TELEFONO")
                );

                PedidoLavado pedido;
                String tipoServicio = rs.getString("TIPO_SERVICIO");
                if ("NORMAL".equalsIgnoreCase(tipoServicio)) {
                    pedido = new LavadoNormal(
                            rs.getString("CODIGO"),
                            rs.getDate("FECHA_INGRESO").toLocalDate(),
                            rs.getInt("CANTIDAD_PRENDAS"),
                            cli,
                            rs.getDouble("PESO_KG"),
                            rs.getString("TIPO_SECADO")
                    );
                } else {
                    pedido = new LavadoSeco(
                            rs.getString("CODIGO"),
                            rs.getDate("FECHA_INGRESO").toLocalDate(),
                            rs.getInt("CANTIDAD_PRENDAS"),
                            cli,
                            rs.getString("CATEGORIA_PRENDA"),
                            rs.getInt("TRATAMIENTO_ANTIMANCHAS") == 1
                    );
                }
                pedido.setEstado(rs.getString("ESTADO"));
                lista.add(pedido);
            }
        }
        return lista;
    }

    @Override
    public boolean guardar(PedidoLavado p) throws SQLException {
        String sqlPedido = """
            INSERT INTO T_PEDIDO_LAVADO (CODIGO, TIPO_SERVICIO, FECHA_INGRESO, CANTIDAD_PRENDAS, ESTADO, FK_RUT_CLIENTE)
            VALUES (?, ?, ?, ?, ?, ?)
            """;

        Connection conn = null;
        try {
            conn = ConexionBD.obtenerConexion();
            conn.setAutoCommit(false);

            asegurarCliente(conn, p.getCliente());

            int filasPedido;
            try (PreparedStatement psPed = conn.prepareStatement(sqlPedido)) {
                psPed.setString(1, p.getCodigo());
                psPed.setString(2, (p instanceof LavadoNormal) ? "NORMAL" : "SECO");
                psPed.setDate(3, Date.valueOf(p.getFechaIngreso()));
                psPed.setInt(4, p.getCantidadPrendas());
                psPed.setString(5, p.getEstado());
                psPed.setString(6, p.getCliente().getRut());
                filasPedido = psPed.executeUpdate();
            }

            int filasDetalle = insertarDetalleSubtipo(conn, p);

            conn.commit();
            return filasPedido > 0 && filasDetalle > 0;
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ignored) {
                }
            }
            throw e;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                } catch (SQLException ignored) {
                }
                ConexionBD.cerrarConexion(conn);
            }
        }
    }

    @Override
    public boolean actualizar(PedidoLavado p) throws SQLException {
        String sqlPedido = """
            UPDATE T_PEDIDO_LAVADO
            SET TIPO_SERVICIO = ?, FECHA_INGRESO = ?, CANTIDAD_PRENDAS = ?, FK_RUT_CLIENTE = ?
            WHERE CODIGO = ?
            """;
        String delNormal = "DELETE FROM T_LAVADO_NORMAL WHERE CODIGO_PEDIDO = ?";
        String delSeco = "DELETE FROM T_LAVADO_SECO WHERE CODIGO_PEDIDO = ?";

        Connection conn = null;
        try {
            conn = ConexionBD.obtenerConexion();
            conn.setAutoCommit(false);

            asegurarCliente(conn, p.getCliente());

            int filas;
            try (PreparedStatement psPed = conn.prepareStatement(sqlPedido)) {
                psPed.setString(1, (p instanceof LavadoNormal) ? "NORMAL" : "SECO");
                psPed.setDate(2, Date.valueOf(p.getFechaIngreso()));
                psPed.setInt(3, p.getCantidadPrendas());
                psPed.setString(4, p.getCliente().getRut());
                psPed.setString(5, p.getCodigo());
                filas = psPed.executeUpdate();
            }

            try (PreparedStatement psDelN = conn.prepareStatement(delNormal);
                 PreparedStatement psDelS = conn.prepareStatement(delSeco)) {
                psDelN.setString(1, p.getCodigo());
                psDelN.executeUpdate();
                psDelS.setString(1, p.getCodigo());
                psDelS.executeUpdate();
            }

            int filasDetalle = insertarDetalleSubtipo(conn, p);

            conn.commit();
            return filas > 0 && filasDetalle > 0;
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ignored) {
                }
            }
            throw e;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                } catch (SQLException ignored) {
                }
                ConexionBD.cerrarConexion(conn);
            }
        }
    }

    private void asegurarCliente(Connection conn, Cliente cliente) throws SQLException {
        String buscar = "SELECT RUT FROM T_CLIENTE WHERE UPPER(RUT) = UPPER(?)";
        boolean existe;
        try (PreparedStatement ps = conn.prepareStatement(buscar)) {
            ps.setString(1, cliente.getRut());
            try (ResultSet rs = ps.executeQuery()) {
                existe = rs.next();
            }
        }

        if (!existe) {
            String insert = "INSERT INTO T_CLIENTE (RUT, NOMBRE_COMPLETO, TELEFONO) VALUES (?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(insert)) {
                ps.setString(1, cliente.getRut());
                ps.setString(2, cliente.getNombreCompleto());
                ps.setString(3, cliente.getTelefono());
                ps.executeUpdate();
            }
        }
    }

    private int insertarDetalleSubtipo(Connection conn, PedidoLavado p) throws SQLException {
        if (p instanceof LavadoNormal ln) {
            String sqlNormal = "INSERT INTO T_LAVADO_NORMAL (CODIGO_PEDIDO, PESO_KG, TIPO_SECADO) VALUES (?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sqlNormal)) {
                ps.setString(1, ln.getCodigo());
                ps.setDouble(2, ln.getPesoKg());
                ps.setString(3, ln.getTipoSecado());
                return ps.executeUpdate();
            }
        } else if (p instanceof LavadoSeco ls) {
            String sqlSeco = "INSERT INTO T_LAVADO_SECO (CODIGO_PEDIDO, CATEGORIA_PRENDA, TRATAMIENTO_ANTIMANCHAS) VALUES (?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sqlSeco)) {
                ps.setString(1, ls.getCodigo());
                ps.setString(2, ls.getCategoriaPrenda());
                ps.setInt(3, ls.isTratamientoAntimanchas() ? 1 : 0);
                return ps.executeUpdate();
            }
        }
        return 0;
    }

    @Override
    public boolean actualizarEstado(String codigo, String nuevoEstado) throws SQLException {
        String sql = "UPDATE T_PEDIDO_LAVADO SET ESTADO = ? WHERE CODIGO = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nuevoEstado);
            ps.setString(2, codigo);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean eliminar(String codigo) throws SQLException {
        String sql = "DELETE FROM T_PEDIDO_LAVADO WHERE CODIGO = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigo);
            return ps.executeUpdate() > 0;
        }
    }

    public ClienteDAO getClienteDAO() {
        return clienteDAO;
    }
}
