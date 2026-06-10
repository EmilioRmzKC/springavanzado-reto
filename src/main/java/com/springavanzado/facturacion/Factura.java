package com.springavanzado.facturacion;

import java.io.Serializable;
import java.time.LocalDateTime;

public class Factura implements Serializable {
    private String id;
    private String cliente;
    private Double monto;
    private String concepto;
    private LocalDateTime fechaGeneracion;
    private FacturaStatus estado;

    public Factura() {
    }

    public Factura(String id, String cliente, Double monto, String concepto, LocalDateTime fechaGeneracion, FacturaStatus estado) {
        this.id = id;
        this.cliente = cliente;
        this.monto = monto;
        this.concepto = concepto;
        this.fechaGeneracion = fechaGeneracion;
        this.estado = estado;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getCliente() {
        return cliente;
    }

    public void setCliente(String cliente) {
        this.cliente = cliente;
    }

    public Double getMonto() {
        return monto;
    }

    public void setMonto(Double monto) {
        this.monto = monto;
    }

    public String getConcepto() {
        return concepto;
    }

    public void setConcepto(String concepto) {
        this.concepto = concepto;
    }

    public LocalDateTime getFechaGeneracion() {
        return fechaGeneracion;
    }

    public void setFechaGeneracion(LocalDateTime fechaGeneracion) {
        this.fechaGeneracion = fechaGeneracion;
    }

    public FacturaStatus getEstado() {
        return estado;
    }

    public void setEstado(FacturaStatus estado) {
        this.estado = estado;
    }

    @Override
    public String toString() {
        return "Factura{" +
                "id='" + id + '\'' +
                ", cliente='" + cliente + '\'' +
                ", monto=" + monto +
                ", concepto='" + concepto + '\'' +
                ", fechaGeneracion=" + fechaGeneracion +
                ", estado=" + estado +
                '}';
    }
}
