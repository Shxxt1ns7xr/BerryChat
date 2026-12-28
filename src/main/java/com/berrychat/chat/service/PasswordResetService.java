package com.berrychat.chat.service;

import com.berrychat.chat.entity.User;
import com.berrychat.chat.repository.UserRepository;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PasswordResetService {
    private static final Duration LIFETIME = Duration.ofMinutes(15);
    private final SecureRandom random = new SecureRandom();
    private final UserRepository users;
    private final PasswordEncoder passwords;
    private final ObjectProvider<JavaMailSender> mail;
    private final String from;

    public PasswordResetService(UserRepository users, PasswordEncoder passwords,
            ObjectProvider<JavaMailSender> mail, @Value("${spring.mail.username:}") String from) {
        this.users = users; this.passwords = passwords; this.mail = mail; this.from = from;
    }

    @Transactional
    public void request(String email) {
        User user = users.findByEmail(email.trim().toLowerCase()).orElse(null);
        if (user == null) return;
        // At most one new code every 2 minutes.
        if (user.getResetExpires() != null
                && user.getResetExpires().isAfter(Instant.now().plus(LIFETIME).minusSeconds(120))) return;
        String code = String.format("%08d", random.nextInt(100_000_000));
        user.startReset(passwords.encode(code), Instant.now().plus(LIFETIME));
        JavaMailSender sender = mail.getIfAvailable();
        if (sender == null) {
            // Local development only: no mail server is configured.
            System.out.println("PASSWORD RESET CODE for " + user.getEmail() + ": " + code);
            return;
        }
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(user.getEmail());
        message.setSubject("Your BerryChat reset code");
        message.setText("Your code is " + code + ". It expires in 15 minutes.");
        try { sender.send(message); }
        catch (MailException e) { System.err.println("Could not send reset email: " + e.getMessage()); }
    }

    // noRollbackFor keeps the count of wrong attempts.
    @Transactional(noRollbackFor = ResponseStatusException.class)
    public void reset(String email, String code, String newPassword) {
        User user = users.findByEmail(email.trim().toLowerCase()).orElse(null);
        if (user == null || user.getResetHash() == null || user.getResetExpires().isBefore(Instant.now())
                || user.getResetTries() >= 5) throw invalid();
        if (!passwords.matches(code.trim(), user.getResetHash())) {
            user.failReset();
            throw invalid();
        }
        user.changePassword(passwords.encode(newPassword));
    }

    private ResponseStatusException invalid() {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, "Wrong or expired code. Request a new one.");
    }
}
