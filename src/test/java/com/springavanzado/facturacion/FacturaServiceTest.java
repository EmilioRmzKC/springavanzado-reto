package com.springavanzado.facturacion;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.awaitility.Awaitility;

import static org.junit.jupiter.api.Assertions.*;
import static java.util.concurrent.TimeUnit.*;

@DisplayName("Tests para FacturaService")
class FacturaServiceTest {
    private FacturaService facturaService;
    private AsyncFacturaStore asyncFacturaStore;

    @BeforeEach
    void setUp() {
        asyncFacturaStore = new AsyncFacturaStore();
        facturaService = new FacturaService(asyncFacturaStore);
    }

    @Test
    @DisplayName("generarFactura debe retornar una factura válida")
    void testGenerarFacturaExitoso() {
        FacturaRequest request = new FacturaRequest("Cliente A", 100.0, "Servicio");
        
        Factura factura = facturaService.generarFactura(request);
        
        assertNotNull(factura);
        assertNotNull(factura.getId());
        assertEquals("Cliente A", factura.getCliente());
        assertEquals(100.0, factura.getMonto());
        assertEquals("Servicio", factura.getConcepto());
        assertEquals(FacturaStatus.COMPLETADA, factura.getEstado());
        assertNotNull(factura.getFechaGeneracion());
    }

    @Test
    @DisplayName("generarFactura lanza excepción si cliente es vacío")
    void testGenerarFacturaClienteVacio() {
        FacturaRequest request = new FacturaRequest("", 100.0, "Servicio");
        
        assertThrows(IllegalArgumentException.class, () -> facturaService.generarFactura(request));
    }

    @Test
    @DisplayName("generarFactura lanza excepción si monto es inválido")
    void testGenerarFacturaMontoInvalido() {
        FacturaRequest request = new FacturaRequest("Cliente A", 0.0, "Servicio");
        
        assertThrows(IllegalArgumentException.class, () -> facturaService.generarFactura(request));
    }

    @Test
    @DisplayName("generarFacturaAsync debe retornar un ID")
    void testGenerarFacturaAsyncRetornaId() {
        FacturaRequest request = new FacturaRequest("Cliente B", 200.0, "Consultoría");
        
        String id = facturaService.generarFacturaAsync(request);
        
        assertNotNull(id);
        assertTrue(asyncFacturaStore.existe(id));
    }

    @Test
    @DisplayName("generarFacturaAsync debe marcar como PENDIENTE inicialmente")
    void testGenerarFacturaAsyncPendiente() {
        FacturaRequest request = new FacturaRequest("Cliente B", 200.0, "Consultoría");
        
        String id = facturaService.generarFacturaAsync(request);
        FacturaStatus estado = asyncFacturaStore.obtenerEstado(id);
        
        assertEquals(FacturaStatus.PENDIENTE, estado);
    }

    @Test
    @DisplayName("generarFacturaAsync debe completar y guardar factura")
    void testGenerarFacturaAsyncCompletada() {
        FacturaRequest request = new FacturaRequest("Cliente C", 300.0, "Desarrollo");
        
        String id = facturaService.generarFacturaAsync(request);
        
        // Esperar a que la factura se complete (máximo 5 segundos)
        Awaitility.await()
                .timeout(5, SECONDS)
                .untilAsserted(() -> {
                    FacturaStatus estado = asyncFacturaStore.obtenerEstado(id);
                    assertEquals(FacturaStatus.COMPLETADA, estado);
                });
        
        Factura factura = asyncFacturaStore.obtenerFactura(id);
        assertNotNull(factura);
        assertEquals("Cliente C", factura.getCliente());
        assertEquals(300.0, factura.getMonto());
    }

    @Test
    @DisplayName("generarFacturaAsync lanza excepción si cliente es vacío")
    void testGenerarFacturaAsyncClienteVacio() {
        FacturaRequest request = new FacturaRequest("", 100.0, "Servicio");
        
        assertThrows(IllegalArgumentException.class, () -> facturaService.generarFacturaAsync(request));
    }

    @Test
    @DisplayName("AsyncFacturaStore debe guardar y recuperar estado")
    void testAsyncFacturaStoreEstado() {
        AsyncFacturaStore store = new AsyncFacturaStore();
        
        store.marcarPendiente("ID-001");
        assertEquals(FacturaStatus.PENDIENTE, store.obtenerEstado("ID-001"));
        
        store.marcarError("ID-001");
        assertEquals(FacturaStatus.ERROR, store.obtenerEstado("ID-001"));
    }

    @Test
    @DisplayName("AsyncFacturaStore debe guardar y recuperar factura")
    void testAsyncFacturaStoreFactura() {
        AsyncFacturaStore store = new AsyncFacturaStore();
        Factura factura = new Factura("ID-001", "Cliente", 100.0, "Concepto", null, FacturaStatus.COMPLETADA);
        
        store.marcarCompletada("ID-001", factura);
        Factura recuperada = store.obtenerFactura("ID-001");
        
        assertEquals("ID-001", recuperada.getId());
        assertEquals("Cliente", recuperada.getCliente());
    }
}
