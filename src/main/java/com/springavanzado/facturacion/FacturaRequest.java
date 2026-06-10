package com.springavanzado.facturacion;

public class FacturaRequest {
    private String cliente;
    private Double monto;
    private String concepto;

    public FacturaRequest() {
    }

    public FacturaRequest(String cliente, Double monto, String concepto) {
        this.cliente = cliente;
        this.monto = monto;
        this.concepto = concepto;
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

    @Override
    public String toString() {
        return "FacturaRequest{" +
                "cliente='" + cliente + '\'' +
                ", monto=" + monto +
                ", concepto='" + concepto + '\'' +
                '}';
    }
}
