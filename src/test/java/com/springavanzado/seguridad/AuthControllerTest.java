package com.springavanzado.seguridad;

import com.springavanzado.auth.AuthRequest;
import com.springavanzado.auth.AuthController;
import com.springavanzado.auth.JwtTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@DisplayName("Tests para AuthController")
class AuthControllerTest {
    private AuthController authController;
    private JwtTokenProvider jwtTokenProviderMock;

    @BeforeEach
    void setUp() {
        jwtTokenProviderMock = mock(JwtTokenProvider.class);
        authController = new AuthController(jwtTokenProviderMock);
    }

    @Test
    @DisplayName("POST /autenticar debe retornar token para credenciales válidas")
    void testAutenticarConCredencialesValidas() {
        AuthRequest request = new AuthRequest("developer", "12345");
        String expectedToken = "Bearer eyJhbGciOiJIUzUxMiJ9...";
        when(jwtTokenProviderMock.generateToken("developer")).thenReturn(expectedToken.replace("Bearer ", ""));

        ResponseEntity<?> response = authController.autenticar(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
    }

    @Test
    @DisplayName("POST /autenticar debe retornar 401 para credenciales inválidas")
    void testAutenticarConCredencialesInvalidas() {
        AuthRequest request = new AuthRequest("invalid", "wrong");

        ResponseEntity<?> response = authController.autenticar(request);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
    }

    @Test
    @DisplayName("POST /autenticar debe retornar 401 si contraseña es incorrecta")
    void testAutenticarConPasswordIncorrecto() {
        AuthRequest request = new AuthRequest("developer", "wrong");

        ResponseEntity<?> response = authController.autenticar(request);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
    }

    @Test
    @DisplayName("POST /autenticar debe retornar 401 si usuario es incorrecto")
    void testAutenticarConUsuarioIncorrecto() {
        AuthRequest request = new AuthRequest("invalid", "12345");

        ResponseEntity<?> response = authController.autenticar(request);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
    }
}
