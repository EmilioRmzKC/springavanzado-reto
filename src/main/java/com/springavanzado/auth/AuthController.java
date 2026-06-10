package com.springavanzado.auth;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/autenticar")
public class AuthController {
    private final JwtTokenProvider jwtTokenProvider;

    public AuthController(JwtTokenProvider jwtTokenProvider) {
        this.jwtTokenProvider = jwtTokenProvider;
    }

    @PostMapping
    public ResponseEntity<?> autenticar(@RequestBody AuthRequest request) {
        // Credenciales válidas: developer/12345
        if ("developer".equals(request.getUsername()) && "12345".equals(request.getPassword())) {
            String token = jwtTokenProvider.generateToken(request.getUsername());
            return ResponseEntity.ok(new AuthResponse("Bearer " + token));
        }

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
    }
}
