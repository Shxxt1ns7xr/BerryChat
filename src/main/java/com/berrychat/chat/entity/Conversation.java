package com.berrychat.chat.entity;

import jakarta.persistence.*;

@Entity @Table(name = "conversations")
public class Conversation {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false, unique = true, length = 41) private String pairKey;
    @Column(length = 40) private String name;
    private Long ownerId;
    protected Conversation() {}
    public Conversation(String pairKey) { this.pairKey = pairKey; }
    public void group(String name, Long ownerId) { this.name = name; this.ownerId = ownerId; }
    public String getName() { return name; }
    public Long getOwnerId() { return ownerId; }
    public Long getId() { return id; }
}
