package com.springavanzado.facturacion;

import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Service
public class FacturaService {
    private final AsyncFacturaStore asyncFacturaStore;
    private final ExecutorService executorService;

    public FacturaService(AsyncFacturaStore asyncFacturaStore) {
        this.asyncFacturaStore = asyncFacturaStore;
        this.executorService = Executors.newFixedThreadPool(5);
    }

    /**
     * Versión original v1 síncrona. NO MODIFICAR.
     */
    public Factura generarFactura(FacturaRequest req) {
        if (req.getCliente() == null || req.getCliente().isEmpty()) {
            throw new IllegalArgumentException("Cliente no puede estar vacío");
        }
        if (req.getMonto() == null || req.getMonto() <= 0) {
            throw new IllegalArgumentException("Monto debe ser mayor a 0");
        }

        String id = UUID.randomUUID().toString();
        Factura factura = new Factura(
                id,
                req.getCliente(),
                req.getMonto(),
                req.getConcepto(),
                LocalDateTime.now(),
                FacturaStatus.COMPLETADA
        );

        // Simular latencia de procesamiento
        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Procesamiento interrumpido", e);
        }

        return factura;
    }

    /**
     * Versión v2 asíncrona. Genera un ID, marca como PENDIENTE y ejecuta en background.
     */
    public String generarFacturaAsync(FacturaRequest req) {
        if (req.getCliente() == null || req.getCliente().isEmpty()) {
            throw new IllegalArgumentException("Cliente no puede estar vacío");
        }
        if (req.getMonto() == null || req.getMonto() <= 0) {
            throw new IllegalArgumentException("Monto debe ser mayor a 0");
        }

        String id = UUID.randomUUID().toString();
        asyncFacturaStore.marcarPendiente(id);

        // Ejecutar en background
        executorService.submit(() -> {
            try {
                Factura factura = generarFactura(req);
                factura.setId(id);
                asyncFacturaStore.marcarCompletada(id, factura);
            } catch (Exception e) {
                asyncFacturaStore.marcarError(id);
            }
        });

        return id;
    }
}
