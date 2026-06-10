package com.springavanzado.facturacion;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/v2/factura")
public class FacturacionV2Controller {
    private final FacturaService facturaService;
    private final AsyncFacturaStore asyncFacturaStore;

    public FacturacionV2Controller(FacturaService facturaService, AsyncFacturaStore asyncFacturaStore) {
        this.facturaService = facturaService;
        this.asyncFacturaStore = asyncFacturaStore;
    }

    @PostMapping
    public ResponseEntity<Map<String, String>> generarFacturaAsync(@RequestBody FacturaRequest request) {
        String id = facturaService.generarFacturaAsync(request);
        
        HttpHeaders headers = new HttpHeaders();
        headers.add("Location", "/v2/factura/" + id);
        headers.add("X-Request-Id", id);

        Map<String, String> response = new HashMap<>();
        response.put("id", id);

        return ResponseEntity
                .status(HttpStatus.ACCEPTED)
                .headers(headers)
                .body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> obtenerFactura(@PathVariable String id) {
        if (!asyncFacturaStore.existe(id)) {
            return ResponseEntity.notFound().build();
        }

        FacturaStatus estado = asyncFacturaStore.obtenerEstado(id);

        if (estado == FacturaStatus.PENDIENTE) {
            return ResponseEntity.noContent().build();
        }

        if (estado == FacturaStatus.COMPLETADA) {
            Factura factura = asyncFacturaStore.obtenerFactura(id);
            return ResponseEntity.ok(factura);
        }

        if (estado == FacturaStatus.ERROR) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }

        return ResponseEntity.notFound().build();
    }
}
