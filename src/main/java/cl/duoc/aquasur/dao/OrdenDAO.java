package cl.duoc.aquasur.dao;

import cl.duoc.aquasur.config.ConexionMySQL;
import cl.duoc.aquasur.model.CategoriaPrenda;
import cl.duoc.aquasur.model.Cliente;
import cl.duoc.aquasur.model.Estado;
import cl.duoc.aquasur.model.LavadoEnSeco;
import cl.duoc.aquasur.model.LavadoPorPeso;
import cl.duoc.aquasur.model.Modalidad;
import cl.duoc.aquasur.model.Orden;

import java.sql.Connection;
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
        String sql = "INSERT INTO orden (codigo, rut_cliente, fecha_ingreso, tipo_servicio,"
                + " modalidad, estado, peso_kg, categoria, cantidad) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conexion = ConexionMySQL.abrir();
             PreparedStatement consulta = conexion.prepareStatement(sql)) {
            consulta.setString(1, orden.getCodigo());
            consulta.setString(2, orden.getCliente().getRut());
            consulta.setDate(3, Date.valueOf(orden.getFechaIngreso()));
            consulta.setString(5, orden.getModalidad().name());
            consulta.setString(6, orden.getEstado().name());

            if (orden instanceof LavadoPorPeso lavado) {
                consulta.setString(4, "POR_PESO");
                consulta.setBigDecimal(7, lavado.getPesoKg());
                consulta.setNull(8, Types.VARCHAR);
                consulta.setNull(9, Types.INTEGER);
            } else if (orden instanceof LavadoEnSeco lavado) {
                consulta.setString(4, "EN_SECO");
                consulta.setNull(7, Types.DECIMAL);
                consulta.setString(8, lavado.getCategoria().name());
                consulta.setInt(9, lavado.getCantidad());
            } else {
                throw new IllegalArgumentException("Tipo de servicio desconocido.");
            }

            consulta.executeUpdate();
        }
    }

    @Override
    public List<Orden> listarTodos() throws SQLException {
        List<Orden> ordenes = new ArrayList<>();
        String sql = "SELECT o.codigo, o.fecha_ingreso, o.tipo_servicio, o.modalidad, o.estado,"
                + " o.peso_kg, o.categoria, o.cantidad, c.rut, c.nombres, c.apellidos, c.telefono, c.correo"
                + " FROM orden o JOIN cliente c ON o.rut_cliente = c.rut";

        try (Connection conexion = ConexionMySQL.abrir();
             PreparedStatement consulta = conexion.prepareStatement(sql);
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
}
