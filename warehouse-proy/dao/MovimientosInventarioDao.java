package org.example.avance2_proydcc.dao;

import org.example.avance2_proydcc.db.ConnectionFactory;
import org.example.avance2_proydcc.model.MovimientosInventarioModel;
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
public class MovimientosInventarioDao implements DaoFactory<MovimientosInventarioModel, Integer> {

    private static final String SQL_INSERT = "INSERT INTO movimientos_inventario (id_producto, id_usuario, tipo, cantidad, motivo, fecha_realizacion) VALUES (?, ?, ?, ?, ?, ?)";
    private static final String SQL_UPDATE = "UPDATE movimientos_inventario SET id_producto = ?, id_usuario = ?, tipo = ?, cantidad = ?, motivo = ?, fecha_realizacion = ? WHERE id = ?";
    private static final String SQL_DELETE = "DELETE FROM movimientos_inventario WHERE id = ?";
    private static final String SQL_FIND_BY_ID = "SELECT id, id_producto, id_usuario, tipo, cantidad, motivo, fecha_realizacion FROM movimientos_inventario WHERE id = ?";
    private static final String SQL_FIND_ALL = "SELECT id, id_producto, id_usuario, tipo, cantidad, motivo, fecha_realizacion FROM movimientos_inventario ORDER BY id";

    @Override
    public MovimientosInventarioModel insert(MovimientosInventarioModel movimiento) {
        try (Connection connection = ConnectionFactory.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {

            statement.setInt(1, movimiento.getProductoId());
            statement.setInt(2, movimiento.getUsuarioId());
            statement.setString(3, movimiento.getTipo());
            statement.setInt(4, movimiento.getCantidad());
            statement.setString(5, movimiento.getMotivo());
            statement.setTimestamp(6, movimiento.getFechaRealizacion());

            int affectedRows = statement.executeUpdate();
            if (affectedRows == 0) {
                throw new RuntimeException("No se pudo insertar el movimiento de inventario en la base de datos.");
            }

            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    movimiento.setId(generatedKeys.getInt(1));
                }
            }

            return movimiento;
        } catch (SQLException error) {
            throw new RuntimeException("Error al insertar el movimiento de inventario: " + error.getMessage(), error);
        }
    }

    @Override
    public boolean update(MovimientosInventarioModel movimiento) {
        try (Connection connection = ConnectionFactory.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_UPDATE)) {

            statement.setInt(1, movimiento.getProductoId());
            statement.setInt(2, movimiento.getUsuarioId());
            statement.setString(3, movimiento.getTipo());
            statement.setInt(4, movimiento.getCantidad());
            statement.setString(5, movimiento.getMotivo());
            statement.setTimestamp(6, movimiento.getFechaRealizacion());
            statement.setInt(7, movimiento.getId());

            return statement.executeUpdate() > 0;
        } catch (SQLException error) {
            throw new RuntimeException("Error al actualizar el movimiento de inventario con ID " + movimiento.getId() + ": " + error.getMessage(), error);
        }
    }

    @Override
    public boolean delete(Integer id) {
        try (Connection connection = ConnectionFactory.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_DELETE)) {

            statement.setInt(1, id);
            return statement.executeUpdate() > 0;
        } catch (SQLException error) {
            throw new RuntimeException("Error al eliminar el movimiento de inventario con ID " + id + ": " + error.getMessage(), error);
        }
    }

    @Override
    public Optional<MovimientosInventarioModel> findById(Integer id) {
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
            throw new RuntimeException("Error al buscar el movimiento de inventario con ID " + id + ": " + error.getMessage(), error);
        }
    }

    @Override
    public List<MovimientosInventarioModel> findAll() {
        List<MovimientosInventarioModel> movimientos = new ArrayList<>();

        try (Connection connection = ConnectionFactory.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_FIND_ALL);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                movimientos.add(mapRow(resultSet));
            }

            return movimientos;
        } catch (SQLException error) {
            throw new RuntimeException("Error al listar movimientos de inventario: " + error.getMessage(), error);
        }
    }

    private MovimientosInventarioModel mapRow(ResultSet resultSet) throws SQLException {
        return new MovimientosInventarioModel(
                resultSet.getTimestamp("fecha_realizacion"),
                resultSet.getString("motivo"),
                resultSet.getInt("cantidad"),
                resultSet.getString("tipo"),
                resultSet.getInt("id_usuario"),
                resultSet.getInt("id_producto"),
                resultSet.getInt("id")
        );
    }
}
