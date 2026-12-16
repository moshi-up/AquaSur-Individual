package cl.duoc.aquasur.dao;

import cl.duoc.aquasur.config.ConexionMySQL;
import cl.duoc.aquasur.model.Cliente;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClienteDAO implements IClienteDAO {

    @Override
    public void guardar(Cliente cliente) throws SQLException {
        String sql = "INSERT INTO cliente (rut, nombres, apellidos, telefono, correo) VALUES (?, ?, ?, ?, ?)";

        try (ConexionMySQL conexion = ConexionMySQL.abrir();
             PreparedStatement consulta = conexion.prepararConsulta(sql)) {
            consulta.setString(1, cliente.getRut());
            consulta.setString(2, cliente.getNombres());
            consulta.setString(3, cliente.getApellidos());
            consulta.setString(4, cliente.getTelefono());
            consulta.setString(5, cliente.getCorreo());
            int filasInsertadas = consulta.executeUpdate();
            if (filasInsertadas != 1) {
                throw new SQLException("El registro del cliente no insertó exactamente una fila.");
            }
        }
    }

    @Override
    public List<Cliente> listarTodos() throws SQLException {
        List<Cliente> clientes = new ArrayList<>();
        String sql = "SELECT rut, nombres, apellidos, telefono, correo FROM cliente";

        try (ConexionMySQL conexion = ConexionMySQL.abrir();
             PreparedStatement consulta = conexion.prepararConsulta(sql);
             ResultSet resultado = consulta.executeQuery()) {
            while (resultado.next()) {
                Cliente cliente = new Cliente(
                        resultado.getString("rut"),
                        resultado.getString("nombres"),
                        resultado.getString("apellidos"),
                        resultado.getString("telefono"),
                        resultado.getString("correo"));
                clientes.add(cliente);
            }
        }

        return clientes;
    }

    @Override
    public boolean actualizar(Cliente cliente) throws SQLException {
        String sql = "UPDATE cliente SET nombres = ?, apellidos = ?, telefono = ?, correo = ? WHERE rut = ?";

        try (ConexionMySQL conexion = ConexionMySQL.abrir();
             PreparedStatement consulta = conexion.prepararConsulta(sql)) {
            consulta.setString(1, cliente.getNombres());
            consulta.setString(2, cliente.getApellidos());
            consulta.setString(3, cliente.getTelefono());
            consulta.setString(4, cliente.getCorreo());
            consulta.setString(5, cliente.getRut());
            return consulta.executeUpdate() > 0;
        }
    }

    @Override
    public boolean eliminar(String rut) throws SQLException {
        String sql = "DELETE FROM cliente WHERE rut = ?";

        try (ConexionMySQL conexion = ConexionMySQL.abrir();
             PreparedStatement consulta = conexion.prepararConsulta(sql)) {
            consulta.setString(1, rut);
            return consulta.executeUpdate() > 0;
        }
    }
}
