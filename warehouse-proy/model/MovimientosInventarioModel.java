package org.example.avance2_proydcc.model;

import java.sql.Timestamp;

public class MovimientosInventarioModel {

    private int id;
    private int productoId;
    private int usuarioId;
    private String tipo;
    private int cantidad;
    private String motivo;
    private Timestamp fechaRealizacion;

    public MovimientosInventarioModel() {}

    public MovimientosInventarioModel(Timestamp fechaRealizacion, String motivo, int cantidad, String tipo, int usuarioId, int productoId, int id) {
        this.fechaRealizacion = fechaRealizacion;
        this.motivo = motivo;
        this.cantidad = cantidad;
        this.tipo = tipo;
        this.usuarioId = usuarioId;
        this.productoId = productoId;
        this.id = id;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getProductoId() {
        return productoId;
    }

    public void setProductoId(int productoId) {
        this.productoId = productoId;
    }

    public int getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(int usuarioId) {
        this.usuarioId = usuarioId;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }

    public Timestamp getFechaRealizacion() {
        return fechaRealizacion;
    }

    public void setFechaRealizacion(Timestamp fechaRealizacion) {
        this.fechaRealizacion = fechaRealizacion;
    }

    @Override
    public String toString() {
        return "MovimientosInventarioModel{" +
                "id=" + id +
                ", productoId=" + productoId +
                ", usuarioId=" + usuarioId +
                ", tipo='" + tipo + '\'' +
                ", cantidad=" + cantidad +
                ", motivo='" + motivo + '\'' +
                ", fechaRealizacion=" + fechaRealizacion +
                '}';
    }
}
