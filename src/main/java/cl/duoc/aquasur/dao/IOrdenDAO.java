package cl.duoc.aquasur.dao;

import cl.duoc.aquasur.model.Orden;

import java.sql.SQLException;
import java.util.List;

public interface IOrdenDAO {
    void guardar(Orden orden) throws SQLException;

    List<Orden> listarTodos() throws SQLException;

    boolean actualizar(Orden orden) throws SQLException;

    boolean eliminar(Orden orden) throws SQLException;

    boolean entregar(Orden orden) throws SQLException;
}
