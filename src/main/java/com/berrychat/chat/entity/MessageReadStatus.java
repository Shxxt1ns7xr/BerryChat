package com.berrychat.chat.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity @Table(name = "message_read_status",
    uniqueConstraints = @UniqueConstraint(columnNames = {"message_id", "user_id"}))
public class MessageReadStatus {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional = false, fetch = FetchType.LAZY) private Message message;
    @ManyToOne(optional = false, fetch = FetchType.LAZY) private User user;
    private Instant deliveredAt;
    private Instant readAt;
    protected MessageReadStatus() {}
    public MessageReadStatus(Message message, User user) { this.message = message; this.user = user; }
    public Message getMessage() { return message; }
    public Instant getDeliveredAt() { return deliveredAt; }
    public Instant getReadAt() { return readAt; }
    public void delivered() { if (deliveredAt == null) deliveredAt = Instant.now(); }
    public void read() { delivered(); if (readAt == null) readAt = Instant.now(); }
}
