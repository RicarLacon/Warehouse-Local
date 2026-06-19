package org.example.avance2_proydcc.model;

public class DetalleOrdenCompraModel {

    private int id;
    private int ordenCompraId;
    private int productoId;
    private int cantidad;
    private String detalle;
    
    public DetalleOrdenCompraModel() {}

    public DetalleOrdenCompraModel(int id, int ordenCompraId, int productoId, int cantidad, String detalle) {
        this.id = id;
        this.ordenCompraId = ordenCompraId;
        this.productoId = productoId;
        this.cantidad = cantidad;
        this.detalle = detalle;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getOrdenCompraId() {
        return ordenCompraId;
    }

    public void setOrdenCompraId(int ordenCompraId) {
        this.ordenCompraId = ordenCompraId;
    }

    public int getProductoId() {
        return productoId;
    }

    public void setProductoId(int productoId) {
        this.productoId = productoId;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }

    public String getDetalle() {
        return detalle;
    }

    public void setDetalle(String detalle) {
        this.detalle = detalle;
    }

    @Override
    public String toString() {
        return "DetalleOrdenCompraModel{" +
                "id=" + id +
                ", ordenCompraId=" + ordenCompraId +
                ", productoId=" + productoId +
                ", cantidad=" + cantidad +
                ", detalle='" + detalle + '\'' +
                '}';
    }
}
