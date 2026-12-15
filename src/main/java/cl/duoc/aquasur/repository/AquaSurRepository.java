package cl.duoc.aquasur.repository;

import cl.duoc.aquasur.dao.IClienteDAO;
import cl.duoc.aquasur.dao.IOrdenDAO;
import cl.duoc.aquasur.model.Cliente;
import cl.duoc.aquasur.model.Orden;

import java.sql.SQLException;
import java.util.List;

public class AquaSurRepository {
    private final IClienteDAO clienteDAO;
    private final IOrdenDAO ordenDAO;

    public AquaSurRepository(IClienteDAO clienteDAO, IOrdenDAO ordenDAO) {
        this.clienteDAO = clienteDAO;
        this.ordenDAO = ordenDAO;
    }

    public List<Cliente> listarClientes() throws SQLException {
        return clienteDAO.listarTodos();
    }

    public void guardarCliente(Cliente cliente) throws SQLException {
        clienteDAO.guardar(cliente);
    }

    public boolean actualizarCliente(Cliente cliente) throws SQLException {
        return clienteDAO.actualizar(cliente);
    }

    public boolean eliminarCliente(String rut) throws SQLException {
        return clienteDAO.eliminar(rut);
    }

    public List<Orden> listarOrdenes() throws SQLException {
        return ordenDAO.listarTodos();
    }

    public void guardarOrden(Orden orden) throws SQLException {
        ordenDAO.guardar(orden);
    }

    public boolean actualizarOrden(Orden orden) throws SQLException {
        return ordenDAO.actualizar(orden);
    }

    public boolean eliminarOrden(Orden orden) throws SQLException {
        return ordenDAO.eliminar(orden);
    }

    public boolean entregarOrden(Orden orden) throws SQLException {
        return ordenDAO.entregar(orden);
    }
}
