package com.berrychat.chat.controller;

import com.berrychat.chat.dto.Dtos.*;
import com.berrychat.chat.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class AuthController {
    private final AuthService service;
    public AuthController(AuthService service) { this.service = service; }

    @PostMapping("/auth/register") public Auth register(@Valid @RequestBody Register r) { return service.register(r); }
    @PostMapping("/auth/login") public Auth login(@Valid @RequestBody Login r) { return service.login(r); }
    @PutMapping("/users/me") public Profile update(@Valid @RequestBody Update r, Authentication a) {
        return service.update(Long.valueOf(a.getName()), r);
    }
    @PutMapping("/users/me/password") public Auth password(@Valid @RequestBody Password r, Authentication a) {
        return service.changePassword(Long.valueOf(a.getName()), r);
    }
    @GetMapping("/users/me") public Profile me(Authentication a) { return service.profile(Long.valueOf(a.getName())); }
}
