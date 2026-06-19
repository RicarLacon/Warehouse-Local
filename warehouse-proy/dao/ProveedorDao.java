package org.example.avance2_proydcc.dao;

import org.example.avance2_proydcc.db.ConnectionFactory;
import org.example.avance2_proydcc.model.ProveedorModel;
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
public class ProveedorDao implements DaoFactory<ProveedorModel, Integer> {

    private static final String SQL_INSERT = "INSERT INTO proveedor (nombre, telefono, correo) VALUES (?, ?, ?)";
    private static final String SQL_UPDATE = "UPDATE proveedor SET nombre = ?, telefono = ?, correo = ? WHERE id = ?";
    private static final String SQL_DELETE = "DELETE FROM proveedor WHERE id = ?";
    private static final String SQL_FIND_BY_ID = "SELECT id, nombre, telefono, correo FROM proveedor WHERE id = ?";
    private static final String SQL_FIND_ALL = "SELECT id, nombre, telefono, correo FROM proveedor ORDER BY id";

    @Override
    public ProveedorModel insert(ProveedorModel proveedor) {
        try (Connection connection = ConnectionFactory.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, proveedor.getNombre());
            statement.setString(2, proveedor.getTelefono());
            statement.setString(3, proveedor.getCorreo());

            int affectedRows = statement.executeUpdate();
            if (affectedRows == 0) {
                throw new RuntimeException("No se pudo insertar el proveedor en la base de datos.");
            }

            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    proveedor.setId(generatedKeys.getInt(1));
                }
            }

            return proveedor;
        } catch (SQLException error) {
            throw new RuntimeException("Error al insertar el proveedor: " + error.getMessage(), error);
        }
    }

    @Override
    public boolean update(ProveedorModel proveedor) {
        try (Connection connection = ConnectionFactory.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_UPDATE)) {

            statement.setString(1, proveedor.getNombre());
            statement.setString(2, proveedor.getTelefono());
            statement.setString(3, proveedor.getCorreo());
            statement.setInt(4, proveedor.getId());

            return statement.executeUpdate() > 0;
        } catch (SQLException error) {
            throw new RuntimeException("Error al actualizar el proveedor con ID " + proveedor.getId() + ": " + error.getMessage(), error);
        }
    }

    @Override
    public boolean delete(Integer id) {
        try (Connection connection = ConnectionFactory.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_DELETE)) {

            statement.setInt(1, id);
            return statement.executeUpdate() > 0;
        } catch (SQLException error) {
            throw new RuntimeException("Error al eliminar el proveedor con ID " + id + ": " + error.getMessage(), error);
        }
    }

    @Override
    public Optional<ProveedorModel> findById(Integer id) {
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
            throw new RuntimeException("Error al buscar el proveedor con ID " + id + ": " + error.getMessage(), error);
        }
    }

    @Override
    public List<ProveedorModel> findAll() {
        List<ProveedorModel> proveedores = new ArrayList<>();

        try (Connection connection = ConnectionFactory.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_FIND_ALL);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                proveedores.add(mapRow(resultSet));
            }

            return proveedores;
        } catch (SQLException error) {
            throw new RuntimeException("Error al listar proveedores: " + error.getMessage(), error);
        }
    }

    private ProveedorModel mapRow(ResultSet resultSet) throws SQLException {
        return new ProveedorModel(
                resultSet.getInt("id"),
                resultSet.getString("nombre"),
                resultSet.getString("telefono"),
                resultSet.getString("correo")
        );
    }
}
