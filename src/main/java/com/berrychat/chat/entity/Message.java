package com.berrychat.chat.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity @Table(name = "messages")
public class Message {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional = false, fetch = FetchType.LAZY) private Conversation conversation;
    @ManyToOne(optional = false, fetch = FetchType.LAZY) private User sender;
    @Column(nullable = false, length = 2000) private String content;
    @Column(nullable = false) private Instant createdAt = Instant.now();
    private String attachment;
    private String attachmentType;
    @Column(nullable = false) private boolean edited;
    protected Message() {}
    public Message(Conversation conversation, User sender, String content) {
        this.conversation = conversation; this.sender = sender; this.content = content;
    }
    public void edit(String text) { content = text; edited = true; }
    public void attach(String file, String type) { attachment = file; attachmentType = type; }
    public String getAttachment() { return attachment; }
    public String getAttachmentType() { return attachmentType; }
    public boolean isEdited() { return edited; }
    public Long getId() { return id; }
    public Conversation getConversation() { return conversation; }
    public User getSender() { return sender; }
    public String getContent() { return content; }
    public Instant getCreatedAt() { return createdAt; }
}
