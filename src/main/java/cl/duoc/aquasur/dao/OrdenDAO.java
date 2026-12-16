package cl.duoc.aquasur.dao;

import cl.duoc.aquasur.config.ConexionMySQL;
import cl.duoc.aquasur.model.CategoriaPrenda;
import cl.duoc.aquasur.model.Cliente;
import cl.duoc.aquasur.model.Estado;
import cl.duoc.aquasur.model.LavadoEnSeco;
import cl.duoc.aquasur.model.LavadoPorPeso;
import cl.duoc.aquasur.model.Modalidad;
import cl.duoc.aquasur.model.Orden;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class OrdenDAO implements IOrdenDAO {
    @Override
    public void guardar(Orden orden) throws SQLException {
        String sql = "INSERT INTO orden (peso_kg, categoria, cantidad, tipo_servicio, codigo,"
                + " rut_cliente, fecha_ingreso, modalidad, estado) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (ConexionMySQL conexion = ConexionMySQL.abrir();
             PreparedStatement consulta = conexion.prepararConsulta(sql)) {
            consulta.setString(4, asignarDatosServicio(consulta, orden));
            consulta.setString(5, orden.getCodigo());
            consulta.setString(6, orden.getCliente().getRut());
            consulta.setDate(7, Date.valueOf(orden.getFechaIngreso()));
            consulta.setString(8, orden.getModalidad().name());
            consulta.setString(9, orden.getEstado().name());
            int filasInsertadas = consulta.executeUpdate();
            if (filasInsertadas != 1) {
                throw new SQLException("El registro de la orden no insertó exactamente una fila.");
            }
        }
    }

    private String asignarDatosServicio(PreparedStatement consulta, Orden orden) throws SQLException {
        if (orden instanceof LavadoPorPeso lavado) {
            consulta.setBigDecimal(1, lavado.getPesoKg());
            consulta.setNull(2, Types.VARCHAR);
            consulta.setNull(3, Types.INTEGER);
            return "POR_PESO";
        }
        if (orden instanceof LavadoEnSeco lavado) {
            consulta.setNull(1, Types.DECIMAL);
            consulta.setString(2, lavado.getCategoria().name());
            consulta.setInt(3, lavado.getCantidad());
            return "EN_SECO";
        }
        throw new IllegalArgumentException("Tipo de servicio desconocido.");
    }

    @Override
    public List<Orden> listarTodos() throws SQLException {
        List<Orden> ordenes = new ArrayList<>();
        String sql = "SELECT o.codigo, o.fecha_ingreso, o.tipo_servicio, o.modalidad, o.estado,"
                + " o.peso_kg, o.categoria, o.cantidad, c.rut, c.nombres, c.apellidos, c.telefono, c.correo"
                + " FROM orden o JOIN cliente c ON o.rut_cliente = c.rut";

        try (ConexionMySQL conexion = ConexionMySQL.abrir();
             PreparedStatement consulta = conexion.prepararConsulta(sql);
             ResultSet resultado = consulta.executeQuery()) {
            while (resultado.next()) {
                Cliente cliente = new Cliente(resultado.getString("rut"), resultado.getString("nombres"),
                        resultado.getString("apellidos"), resultado.getString("telefono"),
                        resultado.getString("correo"));
                String codigo = resultado.getString("codigo");
                LocalDate fecha = resultado.getDate("fecha_ingreso").toLocalDate();
                Modalidad modalidad = Modalidad.valueOf(resultado.getString("modalidad"));
                Estado estado = Estado.valueOf(resultado.getString("estado"));
                String servicio = resultado.getString("tipo_servicio");

                if ("POR_PESO".equals(servicio)) {
                    ordenes.add(new LavadoPorPeso(codigo, cliente, fecha, modalidad, estado,
                            resultado.getBigDecimal("peso_kg")));
                } else if ("EN_SECO".equals(servicio)) {
                    CategoriaPrenda categoria = CategoriaPrenda.valueOf(resultado.getString("categoria"));
                    ordenes.add(new LavadoEnSeco(codigo, cliente, fecha, modalidad, estado,
                            categoria, resultado.getInt("cantidad")));
                } else {
                    throw new SQLException("Tipo de servicio desconocido en la orden " + codigo + ".");
                }
            }
        }

        return ordenes;
    }

    @Override
    public boolean actualizar(Orden orden) throws SQLException {
        orden.verificarPendiente();
        String sql = "UPDATE orden SET peso_kg = ?, categoria = ?, cantidad = ?, rut_cliente = ?, modalidad = ?"
                + " WHERE tipo_servicio = ? AND codigo = ? AND estado = 'PENDIENTE'";
        try (ConexionMySQL conexion = ConexionMySQL.abrir();
             PreparedStatement consulta = conexion.prepararConsulta(sql)) {
            String servicio = asignarDatosServicio(consulta, orden);
            consulta.setString(4, orden.getCliente().getRut());
            consulta.setString(5, orden.getModalidad().name());
            consulta.setString(6, servicio);
            consulta.setString(7, orden.getCodigo());
            return consulta.executeUpdate() > 0;
        }
    }

    @Override
    public boolean eliminar(Orden orden) throws SQLException {
        return ejecutarSobrePendiente(orden, "DELETE FROM orden WHERE codigo = ? AND estado = 'PENDIENTE'");
    }

    @Override
    public boolean entregar(Orden orden) throws SQLException {
        return ejecutarSobrePendiente(orden,
                "UPDATE orden SET estado = 'ENTREGADA' WHERE codigo = ? AND estado = 'PENDIENTE'");
    }

    private boolean ejecutarSobrePendiente(Orden orden, String sql) throws SQLException {
        orden.verificarPendiente();
        try (ConexionMySQL conexion = ConexionMySQL.abrir();
             PreparedStatement consulta = conexion.prepararConsulta(sql)) {
            consulta.setString(1, orden.getCodigo());
            return consulta.executeUpdate() > 0;
        }
    }
}
