package org.example.avance2_proydcc.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.example.avance2_proydcc.db.ConnectionFactory;
import org.example.avance2_proydcc.model.CategoriaModel;
import org.springframework.stereotype.Repository;

@Repository
public class CategoriaDao implements DaoFactory<CategoriaModel, Integer> {

    private static final String SQL_INSERT = "INSERT INTO categoria (nombre, descripcion, estado, fecha_creacion) VALUES (?, ?, ?, ?)";
    private static final String SQL_UPDATE = "UPDATE categoria SET nombre = ?, descripcion = ?, estado = ?, fecha_creacion = ? WHERE id = ?";
    private static final String SQL_DELETE = "DELETE FROM categoria WHERE id = ?";
    private static final String SQL_FIND_BY_ID = "SELECT id, nombre, descripcion, estado, fecha_creacion FROM categoria WHERE id = ?";
    private static final String SQL_FIND_ALL = "SELECT id, nombre, descripcion, estado, fecha_creacion FROM categoria ORDER BY id";

    @Override
    public CategoriaModel insert(CategoriaModel categoria) {
        try (Connection connection = ConnectionFactory.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, categoria.getNombre());
            statement.setString(2, categoria.getDescripcion());
            statement.setString(3, categoria.getEstado());
            statement.setTimestamp(4, categoria.getFecha_creacion());

            int affectedRows = statement.executeUpdate();
            if (affectedRows == 0) {
                throw new RuntimeException("No se pudo insertar la categoria en la base de datos.");
            }

            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    categoria.setId(generatedKeys.getInt(1));
                }
            }

            return categoria;

        } catch (SQLException error) {
            throw new RuntimeException("Error al insertar la categoria: " + error.getMessage(), error);
        }
    }

    @Override
    public boolean update(CategoriaModel categoria) {
        try (Connection connection = ConnectionFactory.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_UPDATE)) {

            statement.setString(1, categoria.getNombre());
            statement.setString(2, categoria.getDescripcion());
            statement.setString(3, categoria.getEstado());
            statement.setTimestamp(4, categoria.getFecha_creacion());
            statement.setInt(5, categoria.getId());

            return statement.executeUpdate() > 0;

        } catch (SQLException error) {
            throw new RuntimeException("Error al actualizar la categoria con ID " + categoria.getId() + ": " + error.getMessage(), error);
        }
    }

    @Override
    public boolean delete(Integer id) {
        try (Connection connection = ConnectionFactory.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_DELETE)) {

            statement.setInt(1, id);

            return statement.executeUpdate() > 0;

        } catch (SQLException error) {
            throw new RuntimeException("Error al eliminar la categoria con ID " + id + ": " + error.getMessage(), error);
        }
    }

    @Override
    public Optional<CategoriaModel> findById(Integer id) {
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
            throw new RuntimeException("Error al buscar la categoria con ID " + id + ": " + error.getMessage(), error);
        }
    }

    @Override
    public List<CategoriaModel> findAll() {

        List<CategoriaModel> categorias = new ArrayList<>();

        try (Connection connection = ConnectionFactory.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_FIND_ALL);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                categorias.add(mapRow(resultSet));
            }

            return categorias;
        } catch (SQLException error) {
            throw new RuntimeException("Error al listar las categorias: " + error.getMessage(), error);
        }
    }

    private CategoriaModel mapRow(ResultSet resultSet) throws SQLException {
        return new CategoriaModel(
                resultSet.getInt("id"),
                resultSet.getString("nombre"),
                resultSet.getString("descripcion"),
                resultSet.getString("estado"),
                resultSet.getTimestamp("fecha_creacion")
        );
    }

}
