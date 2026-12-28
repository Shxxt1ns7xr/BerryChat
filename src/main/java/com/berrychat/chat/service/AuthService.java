package com.berrychat.chat.service;

import com.berrychat.chat.dto.Dtos.*;
import com.berrychat.chat.entity.User;
import com.berrychat.chat.repository.UserRepository;
import java.time.Instant;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {
    private final UserRepository users;
    private final PasswordEncoder passwords;
    private final JwtEncoder jwt;

    public AuthService(UserRepository users, PasswordEncoder passwords, JwtEncoder jwt) {
        this.users = users; this.passwords = passwords; this.jwt = jwt;
    }

    public Auth register(Register r) {
        String email = r.email().trim().toLowerCase();
        if (users.existsByEmail(email))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "An account with this email already exists");
        if (users.existsByUsername(r.username()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Username already taken");
        return auth(users.save(new User(r.username(), email, passwords.encode(r.password()))));
    }

    public Auth login(Login r) {
        User u = users.findByEmail(r.email().trim().toLowerCase())
            .filter(x -> passwords.matches(r.password(), x.getPasswordHash()))
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Wrong email or password"));
        return auth(u);
    }

    public Profile profile(Long id) {
        return users.findById(id).map(this::toProfile)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Account not found"));
    }

    @org.springframework.transaction.annotation.Transactional
    public Profile update(Long id, Update r) {
        User u = find(id);
        String email = r.email().trim().toLowerCase();
        if ((!u.getEmail().equalsIgnoreCase(email) && users.existsByEmail(email))
                || (!u.getUsername().equalsIgnoreCase(r.username()) && users.existsByUsername(r.username())))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email or username already taken");
        u.update(r.username(), email, r.mood().trim(), r.avatar());
        return toProfile(u);
    }

    /** Old tokens stop working; a fresh one is returned. */
    @org.springframework.transaction.annotation.Transactional
    public Auth changePassword(Long id, Password r) {
        User u = find(id);
        if (!passwords.matches(r.current(), u.getPasswordHash()))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Wrong current password");
        u.changePassword(passwords.encode(r.next()));
        return auth(u);
    }

    private User find(Long id) {
        return users.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
    }

    private Profile toProfile(User u) { return new Profile(u.getId(), u.getUsername(), u.getEmail(), u.getAvatar(), u.getMood()); }

    private Auth auth(User u) {
        var claims = JwtClaimsSet.builder().subject(u.getId().toString()).claim("v", u.getTokenVersion())
            .issuedAt(Instant.now()).expiresAt(Instant.now().plusSeconds(86400)).build();
        var header = JwsHeader.with(MacAlgorithm.HS256).build();
        return new Auth(jwt.encode(JwtEncoderParameters.from(header, claims)).getTokenValue(), toProfile(u));
    }
}
