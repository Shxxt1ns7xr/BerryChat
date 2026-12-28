package com.berrychat.chat.controller;

import com.berrychat.chat.service.PasswordResetService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.Map;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class PasswordResetController {
    public record Forgot(@NotBlank @Email String email) {}
    public record Reset(@NotBlank @Email String email, @NotBlank String code,
        @NotNull @Size(min = 8, max = 72, message = "Password: 8-72 characters") String password) {}

    private final PasswordResetService service;
    public PasswordResetController(PasswordResetService service) { this.service = service; }

    @PostMapping("/forgot")
    public Map<String, String> forgot(@Valid @RequestBody Forgot body) {
        service.request(body.email());
        return Map.of("message", "If that email has an account, a code has been sent.");
    }

    @PostMapping("/reset")
    public Map<String, String> reset(@Valid @RequestBody Reset body) {
        service.reset(body.email(), body.code(), body.password());
        return Map.of("message", "Password changed. You can log in now.");
    }
}
