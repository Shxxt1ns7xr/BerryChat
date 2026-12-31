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
    private Long replyTo;
    @ElementCollection
    @CollectionTable(name = "message_reactions", joinColumns = @JoinColumn(name = "message_id"))
    @MapKeyColumn(name = "user_id") @Column(name = "emoji", length = 16)
    private java.util.Map<Long, String> reactions = new java.util.HashMap<>();
    @ElementCollection
    @CollectionTable(name = "message_hidden", joinColumns = @JoinColumn(name = "message_id"))
    @Column(name = "user_id")
    private java.util.Set<Long> hiddenFor = new java.util.HashSet<>();
    protected Message() {}
    public Message(Conversation conversation, User sender, String content) {
        this.conversation = conversation; this.sender = sender; this.content = content;
    }
    public void edit(String text) { content = text; edited = true; }
    public void attach(String file, String type) { attachment = file; attachmentType = type; }
    public String getAttachment() { return attachment; }
    public String getAttachmentType() { return attachmentType; }
    public boolean isEdited() { return edited; }
    public void replyTo(Long id) { replyTo = id; }
    public Long getReplyTo() { return replyTo; }
    public java.util.Map<Long, String> getReactions() { return reactions; }
    public java.util.Set<Long> getHiddenFor() { return hiddenFor; }
    public Long getId() { return id; }
    public Conversation getConversation() { return conversation; }
    public User getSender() { return sender; }
    public String getContent() { return content; }
    public Instant getCreatedAt() { return createdAt; }
}
