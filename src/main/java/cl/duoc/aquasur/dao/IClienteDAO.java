package cl.duoc.aquasur.dao;

import cl.duoc.aquasur.model.Cliente;

import java.sql.SQLException;
import java.util.List;

public interface IClienteDAO {
    void guardar(Cliente cliente) throws SQLException;

    List<Cliente> listarTodos() throws SQLException;

    boolean actualizar(Cliente cliente) throws SQLException;

    boolean eliminar(String rut) throws SQLException;
}
