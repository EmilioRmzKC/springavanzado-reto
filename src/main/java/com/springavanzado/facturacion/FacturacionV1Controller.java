package com.springavanzado.facturacion;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/factura")
public class FacturacionV1Controller {
    private final FacturaService facturaService;

    public FacturacionV1Controller(FacturaService facturaService) {
        this.facturaService = facturaService;
    }

    @PostMapping
    public ResponseEntity<Factura> generarFactura(@RequestBody FacturaRequest request) {
        Factura factura = facturaService.generarFactura(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(factura);
    }
}
