package ru.optimus.optishop.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.optimus.optishop.requests.*;
import ru.optimus.optishop.service.TokenService;
import ru.optimus.optishop.token.UserToken;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final TokenService tokenService;

    public AuthController(TokenService tokenService) {
        this.tokenService = tokenService;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> registerUser(@RequestBody RegistrationRequest request) {
        UserToken token = tokenService.registerUser(request.getUsername());

        AuthResponse response = new AuthResponse(
                token.getTokenId(),
                token.getTransactionId(),
                token.getUsername(),
                token.getExpiresAt().toString()
        );

        return ResponseEntity.ok(response);
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("OK");
    }

    @PostMapping("/validate")
    public ResponseEntity<ValidationResponse> validateToken(@RequestBody TokenValidationRequest request) {
        boolean isValid = tokenService.validateToken(request.getTokenId());

        ValidationResponse response = ValidationResponse.builder()
                .valid(isValid)
                .build();

        return ResponseEntity.ok(response);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@RequestBody LogoutRequest request) {
        tokenService.logoutUser(request.getUsername());
        return ResponseEntity.ok().build();
    }
}