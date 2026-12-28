package com.berrychat.chat.controller;

import com.berrychat.chat.service.AccountService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.security.Principal;
import org.springframework.http.HttpStatus;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.*;

@RestController
public class AccountController {
    public record Confirm(@NotBlank String password) {}
    private final AccountService accounts;
    private final SimpMessagingTemplate broker;
    public AccountController(AccountService accounts, SimpMessagingTemplate broker) { this.accounts = accounts; this.broker = broker; }

    @DeleteMapping("/api/users/me")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@Valid @RequestBody Confirm body, Principal p) {
        accounts.delete(Long.valueOf(p.getName()), body.password())
            .forEach(id -> broker.convertAndSendToUser(id.toString(), "/queue/events", "account-deleted"));
    }
}
