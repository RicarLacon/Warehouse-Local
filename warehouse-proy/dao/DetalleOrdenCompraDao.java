package org.example.avance2_proydcc.dao;

import org.example.avance2_proydcc.db.ConnectionFactory;
import org.example.avance2_proydcc.model.DetalleOrdenCompraModel;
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
public class DetalleOrdenCompraDao implements DaoFactory<DetalleOrdenCompraModel, Integer> {

    private static final String SQL_INSERT = "INSERT INTO detalle_orden_compra (id_orden_compra, id_producto, cantidad, detalle) VALUES (?, ?, ?, ?)";
    private static final String SQL_UPDATE = "UPDATE detalle_orden_compra SET id_orden_compra = ?, id_producto = ?, cantidad = ?, detalle = ? WHERE id = ?";
    private static final String SQL_DELETE = "DELETE FROM detalle_orden_compra WHERE id = ?";
    private static final String SQL_FIND_BY_ID = "SELECT id, id_orden_compra, id_producto, cantidad, detalle FROM detalle_orden_compra WHERE id = ?";
    private static final String SQL_FIND_ALL = "SELECT id, id_orden_compra, id_producto, cantidad, detalle FROM detalle_orden_compra ORDER BY id";

    @Override
    public DetalleOrdenCompraModel insert(DetalleOrdenCompraModel detalleOrdenCompra) {
        try (Connection connection = ConnectionFactory.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {

            statement.setInt(1, detalleOrdenCompra.getOrdenCompraId());
            statement.setInt(2, detalleOrdenCompra.getProductoId());
            statement.setInt(3, detalleOrdenCompra.getCantidad());
            statement.setString(4, detalleOrdenCompra.getDetalle());

            int affectedRows = statement.executeUpdate();
            if (affectedRows == 0) {
                throw new RuntimeException("No se pudo insertar el detalle de orden de compra en la base de datos.");
            }

            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    detalleOrdenCompra.setId(generatedKeys.getInt(1));
                }
            }

            return detalleOrdenCompra;
        } catch (SQLException error) {
            throw new RuntimeException("Error al insertar el detalle de orden de compra: " + error.getMessage(), error);
        }
    }

    @Override
    public boolean update(DetalleOrdenCompraModel detalleOrdenCompra) {
        try (Connection connection = ConnectionFactory.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_UPDATE)) {

            statement.setInt(1, detalleOrdenCompra.getOrdenCompraId());
            statement.setInt(2, detalleOrdenCompra.getProductoId());
            statement.setInt(3, detalleOrdenCompra.getCantidad());
            statement.setString(4, detalleOrdenCompra.getDetalle());
            statement.setInt(5, detalleOrdenCompra.getId());

            return statement.executeUpdate() > 0;
        } catch (SQLException error) {
            throw new RuntimeException("Error al actualizar el detalle de orden de compra con ID " + detalleOrdenCompra.getId() + ": " + error.getMessage(), error);
        }
    }

    @Override
    public boolean delete(Integer id) {
        try (Connection connection = ConnectionFactory.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_DELETE)) {

            statement.setInt(1, id);
            return statement.executeUpdate() > 0;
        } catch (SQLException error) {
            throw new RuntimeException("Error al eliminar el detalle de orden de compra con ID " + id + ": " + error.getMessage(), error);
        }
    }

    @Override
    public Optional<DetalleOrdenCompraModel> findById(Integer id) {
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
            throw new RuntimeException("Error al buscar el detalle de orden de compra con ID " + id + ": " + error.getMessage(), error);
        }
    }

    @Override
    public List<DetalleOrdenCompraModel> findAll() {
        List<DetalleOrdenCompraModel> detalles = new ArrayList<>();

        try (Connection connection = ConnectionFactory.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_FIND_ALL);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                detalles.add(mapRow(resultSet));
            }

            return detalles;
        } catch (SQLException error) {
            throw new RuntimeException("Error al listar detalles de orden de compra: " + error.getMessage(), error);
        }
    }

    private DetalleOrdenCompraModel mapRow(ResultSet resultSet) throws SQLException {
        return new DetalleOrdenCompraModel(
                resultSet.getInt("id"),
                resultSet.getInt("id_orden_compra"),
                resultSet.getInt("id_producto"),
                resultSet.getInt("cantidad"),
                resultSet.getString("detalle")
        );
    }
}
