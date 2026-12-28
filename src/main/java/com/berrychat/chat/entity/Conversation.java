package com.berrychat.chat.entity;

import jakarta.persistence.*;

@Entity @Table(name = "conversations")
public class Conversation {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false, unique = true, length = 41) private String pairKey;
    protected Conversation() {}
    public Conversation(String pairKey) { this.pairKey = pairKey; }
    public Long getId() { return id; }
}
