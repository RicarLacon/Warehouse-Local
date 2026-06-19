package org.example.avance2_proydcc.dao;

import org.example.avance2_proydcc.db.ConnectionFactory;
import org.example.avance2_proydcc.model.ProductoModel;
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
public class ProductoDao implements DaoFactory<ProductoModel, Integer> {

    private static final String SQL_INSERT = "INSERT INTO productos (codigo, nombre, descripcion, precio, stock, stock_minimo, categoria_id, proveedor_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
    private static final String SQL_UPDATE = "UPDATE productos SET codigo = ?, nombre = ?, descripcion = ?, precio = ?, stock = ?, stock_minimo = ?, categoria_id = ?, proveedor_id = ? WHERE id = ?";
    private static final String SQL_DELETE = "DELETE FROM productos WHERE id = ?";
    private static final String SQL_FIND_BY_ID = "SELECT id, codigo, nombre, descripcion, precio, stock, stock_minimo, categoria_id, proveedor_id FROM productos WHERE id = ?";
    private static final String SQL_FIND_ALL = "SELECT id, codigo, nombre, descripcion, precio, stock, stock_minimo, categoria_id, proveedor_id FROM productos ORDER BY id";

    @Override
    public ProductoModel insert(ProductoModel producto) {
        try (Connection connection = ConnectionFactory.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, producto.getCodigo());
            statement.setString(2, producto.getNombre());
            statement.setString(3, producto.getDescripcion());
            statement.setDouble(4, producto.getPrecio());
            statement.setInt(5, producto.getStock());
            statement.setInt(6, producto.getStockMinimo());
            statement.setInt(7, producto.getCategoriaId());
            statement.setInt(8, producto.getProveedorId());

            int affectedRows = statement.executeUpdate();
            if (affectedRows == 0) {
                throw new RuntimeException("No se pudo insertar el producto en la base de datos.");
            }

            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    producto.setId(generatedKeys.getInt(1));
                }
            }

            return producto;
        } catch (SQLException error) {
            throw new RuntimeException("Error al insertar el producto: " + error.getMessage(), error);
        }
    }

    @Override
    public boolean update(ProductoModel producto) {
        try (Connection connection = ConnectionFactory.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_UPDATE)) {

            statement.setString(1, producto.getCodigo());
            statement.setString(2, producto.getNombre());
            statement.setString(3, producto.getDescripcion());
            statement.setDouble(4, producto.getPrecio());
            statement.setInt(5, producto.getStock());
            statement.setInt(6, producto.getStockMinimo());
            statement.setInt(7, producto.getCategoriaId());
            statement.setInt(8, producto.getProveedorId());
            statement.setInt(9, producto.getId());

            return statement.executeUpdate() > 0;
        } catch (SQLException error) {
            throw new RuntimeException("Error al actualizar el producto con ID " + producto.getId() + ": " + error.getMessage(), error);
        }
    }

    @Override
    public boolean delete(Integer id) {
        try (Connection connection = ConnectionFactory.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_DELETE)) {

            statement.setInt(1, id);
            return statement.executeUpdate() > 0;
        } catch (SQLException error) {
            throw new RuntimeException("Error al eliminar el producto con ID " + id + ": " + error.getMessage(), error);
        }
    }

    @Override
    public Optional<ProductoModel> findById(Integer id) {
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
            throw new RuntimeException("Error al buscar el producto con ID " + id + ": " + error.getMessage(), error);
        }
    }

    @Override
    public List<ProductoModel> findAll() {
        List<ProductoModel> productos = new ArrayList<>();

        try (Connection connection = ConnectionFactory.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_FIND_ALL);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                productos.add(mapRow(resultSet));
            }

            return productos;
        } catch (SQLException error) {
            throw new RuntimeException("Error al listar productos: " + error.getMessage(), error);
        }
    }

    private ProductoModel mapRow(ResultSet resultSet) throws SQLException {
        return new ProductoModel(
                resultSet.getInt("id"),
                resultSet.getString("codigo"),
                resultSet.getString("nombre"),
                resultSet.getString("descripcion"),
                resultSet.getDouble("precio"),
                resultSet.getInt("stock"),
                resultSet.getInt("stock_minimo"),
                resultSet.getInt("categoria_id"),
                resultSet.getInt("proveedor_id")
        );
    }
}
