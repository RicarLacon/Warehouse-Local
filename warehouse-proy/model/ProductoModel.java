package org.example.avance2_proydcc.model;

public class ProductoModel {

private int id;
private String codigo;
private String nombre;
private String descripcion;
private double precio;
private int stock;
private int stockMinimo;
private int categoriaId;
private int proveedorId;

public ProductoModel() {}

public ProductoModel(int id, String codigo, String nombre, String descripcion, double precio, int stock, int stockMinimo, int categoriaId, int proveedorId) {
    this.id = id;
    this.codigo = codigo;
    this.nombre = nombre;
    this.descripcion = descripcion;
    this.precio = precio;
    this.stock = stock;
    this.stockMinimo = stockMinimo;
    this.categoriaId = categoriaId;
    this.proveedorId = proveedorId;
}

public int getId() {
    return id;
}

public void setId(int id) {
    this.id = id;
}

public String getCodigo() {
    return codigo;
}

public void setCodigo(String codigo) {
    this.codigo = codigo;
}

public String getNombre() {
    return nombre;
}

public void setNombre(String nombre) {
    this.nombre = nombre;
}

public String getDescripcion() {
    return descripcion;
}

public void setDescripcion(String descripcion) {
    this.descripcion = descripcion;
}

public double getPrecio() {
    return precio;
}

public void setPrecio(double precio) {
    this.precio = precio;
}

public int getStock() {
    return stock;
}

public void setStock(int stock) {
    this.stock = stock;
}

public int getStockMinimo() {
    return stockMinimo;
}

public void setStockMinimo(int stockMinimo) {
    this.stockMinimo = stockMinimo;
}

public int getCategoriaId() {
    return categoriaId;
}

public void setCategoriaId(int categoriaId) {
    this.categoriaId = categoriaId;
}

public int getProveedorId() {
    return proveedorId;
}

public void setProveedorId(int proveedorId) {
    this.proveedorId = proveedorId;
}

@Override
public String toString() {
    return "productoModel{" +
            "id=" + id +
            ", codigo='" + codigo + '\'' +
            ", nombre='" + nombre + '\'' +
            ", descripcion='" + descripcion + '\'' +
            ", precio=" + precio +
            ", stock=" + stock +
            ", stockMinimo=" + stockMinimo +
            ", categoriaId=" + categoriaId +
            ", proveedorId=" + proveedorId +
            '}';
}
}
