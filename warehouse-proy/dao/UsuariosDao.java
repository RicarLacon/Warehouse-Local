package org.example.avance2_proydcc.dao;

import org.example.avance2_proydcc.db.ConnectionFactory;
import org.example.avance2_proydcc.model.UsuariosModel;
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
public class UsuariosDao implements DaoFactory<UsuariosModel, Integer> {

    private static final String SQL_INSERT = "INSERT INTO usuarios (nombre, apellidos, fecha_nacimiento, nombre_usuario, correo, contrasena, rol) VALUES (?, ?, ?, ?, ?, ?, ?)";
    private static final String SQL_UPDATE = "UPDATE usuarios SET nombre = ?, apellidos = ?, fecha_nacimiento = ?, nombre_usuario = ?, correo = ?, contrasena = ?, rol = ? WHERE id = ?";
    private static final String SQL_DELETE = "DELETE FROM usuarios WHERE id = ?";
    private static final String SQL_FIND_BY_ID = "SELECT id, nombre, apellidos, fecha_nacimiento, nombre_usuario, correo, contrasena, rol FROM usuarios WHERE id = ?";
    private static final String SQL_FIND_ALL = "SELECT id, nombre, apellidos, fecha_nacimiento, nombre_usuario, correo, contrasena, rol FROM usuarios ORDER BY id";

    @Override
    public UsuariosModel insert(UsuariosModel usuario) {
        try (Connection connection = ConnectionFactory.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, usuario.getNombre());
            statement.setString(2, usuario.getApellidos());
            statement.setTimestamp(3, usuario.getFechaNacimiento());
            statement.setString(4, usuario.getNombreUsuario());
            statement.setString(5, usuario.getCorreo());
            statement.setString(6, usuario.getContrasena());
            statement.setString(7, usuario.getRol());

            int affectedRows = statement.executeUpdate();
            if (affectedRows == 0) {
                throw new RuntimeException("No se pudo insertar el usuario en la base de datos.");
            }

            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    usuario.setId(generatedKeys.getInt(1));
                }
            }

            return usuario;
        } catch (SQLException error) {
            throw new RuntimeException("Error al insertar el usuario: " + error.getMessage(), error);
        }
    }

    @Override
    public boolean update(UsuariosModel usuario) {
        try (Connection connection = ConnectionFactory.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_UPDATE)) {

            statement.setString(1, usuario.getNombre());
            statement.setString(2, usuario.getApellidos());
            statement.setTimestamp(3, usuario.getFechaNacimiento());
            statement.setString(4, usuario.getNombreUsuario());
            statement.setString(5, usuario.getCorreo());
            statement.setString(6, usuario.getContrasena());
            statement.setString(7, usuario.getRol());
            statement.setInt(8, usuario.getId());

            return statement.executeUpdate() > 0;
        } catch (SQLException error) {
            throw new RuntimeException("Error al actualizar el usuario con ID " + usuario.getId() + ": " + error.getMessage(), error);
        }
    }

    @Override
    public boolean delete(Integer id) {
        try (Connection connection = ConnectionFactory.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_DELETE)) {

            statement.setInt(1, id);
            return statement.executeUpdate() > 0;
        } catch (SQLException error) {
            throw new RuntimeException("Error al eliminar el usuario con ID " + id + ": " + error.getMessage(), error);
        }
    }

    @Override
    public Optional<UsuariosModel> findById(Integer id) {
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
            throw new RuntimeException("Error al buscar el usuario con ID " + id + ": " + error.getMessage(), error);
        }
    }

    @Override
    public List<UsuariosModel> findAll() {
        List<UsuariosModel> usuarios = new ArrayList<>();

        try (Connection connection = ConnectionFactory.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_FIND_ALL);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                usuarios.add(mapRow(resultSet));
            }

            return usuarios;
        } catch (SQLException error) {
            throw new RuntimeException("Error al listar usuarios: " + error.getMessage(), error);
        }
    }

    private UsuariosModel mapRow(ResultSet resultSet) throws SQLException {
        return new UsuariosModel(
                resultSet.getInt("id"),
                resultSet.getString("nombre"),
                resultSet.getString("apellidos"),
                resultSet.getTimestamp("fecha_nacimiento"),
                resultSet.getString("nombre_usuario"),
                resultSet.getString("correo"),
                resultSet.getString("contrasena"),
                resultSet.getString("rol")
        );
    }
}
