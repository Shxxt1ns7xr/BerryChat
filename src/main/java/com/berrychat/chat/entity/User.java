package com.berrychat.chat.entity;

import jakarta.persistence.*;

@Entity @Table(name = "users")
public class User {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false, unique = true, length = 30) private String username;
    @Column(nullable = false, unique = true, length = 120) private String email;
    @Column(nullable = false) private String passwordHash;

    private Integer avatar;
    @Column(length = 40) private String mood;
    private Integer tokenVersion;

    private String resetHash;
    private java.time.Instant resetExpires;
    private Integer resetTries;

    protected User() {}
    public User(String username, String email, String passwordHash) {
        this.username = username; this.email = email; this.passwordHash = passwordHash;
    }
    public int getAvatar() { return avatar != null ? avatar : (int) (id % 16); }
    public String getMood() { return mood != null ? mood : "Happy"; }
    public int getTokenVersion() { return tokenVersion != null ? tokenVersion : 0; }
    public void update(String username, String email, String mood, int avatar) {
        this.username = username; this.email = email; this.mood = mood; this.avatar = avatar;
    }
    public void startReset(String hash, java.time.Instant expires) { resetHash = hash; resetExpires = expires; resetTries = 0; }
    public String getResetHash() { return resetHash; }
    public java.time.Instant getResetExpires() { return resetExpires; }
    public int getResetTries() { return resetTries != null ? resetTries : 0; }
    public void failReset() { resetTries = getResetTries() + 1; }
    public void changePassword(String hash) { resetHash = null; resetExpires = null; passwordHash = hash; tokenVersion = getTokenVersion() + 1; }
    public Long getId() { return id; }
    public String getUsername() { return username; }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }
}
