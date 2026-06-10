package com.springavanzado.facturacion;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@DisplayName("Tests para FacturacionV2Controller")
class FacturacionV2ControllerTest {
    private FacturacionV2Controller controller;
    private FacturaService facturaServiceMock;
    private AsyncFacturaStore storeMock;

    @BeforeEach
    void setUp() {
        facturaServiceMock = mock(FacturaService.class);
        storeMock = mock(AsyncFacturaStore.class);
        controller = new FacturacionV2Controller(facturaServiceMock, storeMock);
    }

    @Test
    @DisplayName("POST /v2/factura debe retornar 202 Accepted")
    void testGenerarFacturaAsyncRetorna202() {
        FacturaRequest request = new FacturaRequest("Cliente", 100.0, "Concepto");
        String testId = "test-id-123";
        when(facturaServiceMock.generarFacturaAsync(request)).thenReturn(testId);

        ResponseEntity<Map<String, String>> response = controller.generarFacturaAsync(request);

        assertEquals(HttpStatus.ACCEPTED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(testId, response.getBody().get("id"));
    }

    @Test
    @DisplayName("POST /v2/factura debe incluir headers Location y X-Request-Id")
    void testGenerarFacturaAsyncHeaders() {
        FacturaRequest request = new FacturaRequest("Cliente", 100.0, "Concepto");
        String testId = "test-id-456";
        when(facturaServiceMock.generarFacturaAsync(request)).thenReturn(testId);

        ResponseEntity<Map<String, String>> response = controller.generarFacturaAsync(request);

        assertTrue(response.getHeaders().containsKey("Location"));
        assertTrue(response.getHeaders().containsKey("X-Request-Id"));
        assertEquals("/v2/factura/" + testId, response.getHeaders().getFirst("Location"));
        assertEquals(testId, response.getHeaders().getFirst("X-Request-Id"));
    }

    @Test
    @DisplayName("GET /v2/factura/{id} debe retornar 404 si no existe")
    void testObtenerFacturaNoExiste() {
        when(storeMock.existe("unknown-id")).thenReturn(false);

        ResponseEntity<?> response = controller.obtenerFactura("unknown-id");

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    @DisplayName("GET /v2/factura/{id} debe retornar 204 si está PENDIENTE")
    void testObtenerFacturaPendiente() {
        when(storeMock.existe("pending-id")).thenReturn(true);
        when(storeMock.obtenerEstado("pending-id")).thenReturn(FacturaStatus.PENDIENTE);

        ResponseEntity<?> response = controller.obtenerFactura("pending-id");

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
    }

    @Test
    @DisplayName("GET /v2/factura/{id} debe retornar 200 con factura si está COMPLETADA")
    void testObtenerFacturaCompletada() {
        Factura factura = new Factura("completed-id", "Cliente", 100.0, "Concepto", null, FacturaStatus.COMPLETADA);
        when(storeMock.existe("completed-id")).thenReturn(true);
        when(storeMock.obtenerEstado("completed-id")).thenReturn(FacturaStatus.COMPLETADA);
        when(storeMock.obtenerFactura("completed-id")).thenReturn(factura);

        ResponseEntity<?> response = controller.obtenerFactura("completed-id");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(factura, response.getBody());
    }

    @Test
    @DisplayName("GET /v2/factura/{id} debe retornar 500 si hay ERROR")
    void testObtenerFacturaError() {
        when(storeMock.existe("error-id")).thenReturn(true);
        when(storeMock.obtenerEstado("error-id")).thenReturn(FacturaStatus.ERROR);

        ResponseEntity<?> response = controller.obtenerFactura("error-id");

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }
}
