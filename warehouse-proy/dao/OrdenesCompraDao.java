package org.example.avance2_proydcc.dao;

import org.example.avance2_proydcc.db.ConnectionFactory;
import org.example.avance2_proydcc.model.OrdenesCompraModel;
import org.springframework.stereotype.Repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class OrdenesCompraDao implements DaoFactory<OrdenesCompraModel, Integer> {

    private static final String SQL_INSERT = "INSERT INTO ordenes_compra (id_proveedor, id_usuario, fecha_realizacion, estado) VALUES (?, ?, ?, ?)";
    private static final String SQL_UPDATE = "UPDATE ordenes_compra SET id_proveedor = ?, id_usuario = ?, fecha_realizacion = ?, estado = ? WHERE id = ?";
    private static final String SQL_DELETE = "DELETE FROM ordenes_compra WHERE id = ?";
    private static final String SQL_FIND_BY_ID = "SELECT id, id_proveedor, id_usuario, fecha_realizacion, estado FROM ordenes_compra WHERE id = ?";
    private static final String SQL_FIND_ALL = "SELECT id, id_proveedor, id_usuario, fecha_realizacion, estado FROM ordenes_compra ORDER BY id";

    @Override
    public OrdenesCompraModel insert(OrdenesCompraModel orden) {
        try (Connection connection = ConnectionFactory.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {

            statement.setInt(1, orden.getProveedorId());
            statement.setInt(2, orden.getUsuarioId());
            statement.setTimestamp(3, orden.getFechaRealizacion());
            statement.setString(4, orden.getEstado());

            int affectedRows = statement.executeUpdate();
            if (affectedRows == 0) {
                throw new RuntimeException("No se pudo insertar la orden de compra en la base de datos.");
            }

            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    orden.setId(generatedKeys.getInt(1));
                }
            }

            return orden;
        } catch (SQLException error) {
            throw new RuntimeException("Error al insertar la orden de compra: " + error.getMessage(), error);
        }
    }

    @Override
    public boolean update(OrdenesCompraModel orden) {
        try (Connection connection = ConnectionFactory.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_UPDATE)) {

            statement.setInt(1, orden.getProveedorId());
            statement.setInt(2, orden.getUsuarioId());
            statement.setTimestamp(3, orden.getFechaRealizacion());
            statement.setString(4, orden.getEstado());
            statement.setInt(5, orden.getId());

            return statement.executeUpdate() > 0;
        } catch (SQLException error) {
            throw new RuntimeException("Error al actualizar la orden de compra con ID " + orden.getId() + ": " + error.getMessage(), error);
        }
    }

    @Override
    public boolean delete(Integer id) {
        try (Connection connection = ConnectionFactory.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_DELETE)) {

            statement.setInt(1, id);
            return statement.executeUpdate() > 0;
        } catch (SQLException error) {
            throw new RuntimeException("Error al eliminar la orden de compra con ID " + id + ": " + error.getMessage(), error);
        }
    }

    @Override
    public Optional<OrdenesCompraModel> findById(Integer id) {
        try (Connection connection = ConnectionFactory.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_FIND_BY_ID)) {

            statement.setInt(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapRow(resultSet));
                }
            }

            return Optional.empty();
        } catch (SQLException error) {
            throw new RuntimeException("Error al buscar la orden de compra con ID " + id + ": " + error.getMessage(), error);
        }
    }

    @Override
    public List<OrdenesCompraModel> findAll() {
        List<OrdenesCompraModel> ordenes = new ArrayList<>();

        try (Connection connection = ConnectionFactory.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_FIND_ALL);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                ordenes.add(mapRow(resultSet));
            }

            return ordenes;
        } catch (SQLException error) {
            throw new RuntimeException("Error al listar ordenes de compra: " + error.getMessage(), error);
        }
    }

    private OrdenesCompraModel mapRow(ResultSet resultSet) throws SQLException {
        return new OrdenesCompraModel(
                resultSet.getInt("id"),
                resultSet.getInt("id_proveedor"),
                resultSet.getInt("id_usuario"),
                resultSet.getTimestamp("fecha_realizacion"),
                resultSet.getString("estado")
        );
    }
}
