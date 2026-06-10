package com.springavanzado.facturacion;

import org.springframework.stereotype.Component;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class AsyncFacturaStore {
    private final ConcurrentHashMap<String, FacturaStatus> estadoMap = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, Factura> facturaMap = new ConcurrentHashMap<>();

    public void marcarPendiente(String id) {
        estadoMap.put(id, FacturaStatus.PENDIENTE);
    }

    public void marcarCompletada(String id, Factura factura) {
        estadoMap.put(id, FacturaStatus.COMPLETADA);
        facturaMap.put(id, factura);
    }

    public void marcarError(String id) {
        estadoMap.put(id, FacturaStatus.ERROR);
    }

    public FacturaStatus obtenerEstado(String id) {
        return estadoMap.get(id);
    }

    public Factura obtenerFactura(String id) {
        return facturaMap.get(id);
    }

    public boolean existe(String id) {
        return estadoMap.containsKey(id);
    }

    public void limpiar(String id) {
        estadoMap.remove(id);
        facturaMap.remove(id);
    }
}
