package com.berrychat.chat.entity;

import jakarta.persistence.*;

@Entity @Table(name = "conversation_members",
    uniqueConstraints = @UniqueConstraint(columnNames = {"conversation_id", "user_id"}))
public class ConversationMember {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional = false, fetch = FetchType.LAZY) private Conversation conversation;
    @ManyToOne(optional = false, fetch = FetchType.LAZY) private User user;
    protected ConversationMember() {}
    public ConversationMember(Conversation conversation, User user) { this.conversation = conversation; this.user = user; }
    public Conversation getConversation() { return conversation; }
    public User getUser() { return user; }
}
