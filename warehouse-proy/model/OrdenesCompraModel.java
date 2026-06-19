package org.example.avance2_proydcc.model;

import java.sql.Timestamp;

public class OrdenesCompraModel {

    private int id;
    private int proveedorId;
    private int usuarioId;
    private Timestamp fechaRealizacion;
    private String estado;

    public OrdenesCompraModel() {}

    public OrdenesCompraModel(int id, int proveedorId, int usuarioId, Timestamp fechaRealizacion, String estado) {
        this.id = id;
        this.proveedorId = proveedorId;
        this.usuarioId = usuarioId;
        this.fechaRealizacion = fechaRealizacion;
        this.estado = estado;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getProveedorId() {
        return proveedorId;
    }

    public void setProveedorId(int proveedorId) {
        this.proveedorId = proveedorId;
    }

    public int getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(int usuarioId) {
        this.usuarioId = usuarioId;
    }

    public Timestamp getFechaRealizacion() {
        return fechaRealizacion;
    }

    public void setFechaRealizacion(Timestamp fechaRealizacion) {
        this.fechaRealizacion = fechaRealizacion;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    @Override
    public String toString() {
        return "OrdenesCompraModel{" +
                "id=" + id +
                ", proveedorId=" + proveedorId +
                ", usuarioId=" + usuarioId +
                ", fechaRealizacion=" + fechaRealizacion +
                ", estado='" + estado + '\'' +
                '}';
    }
}
