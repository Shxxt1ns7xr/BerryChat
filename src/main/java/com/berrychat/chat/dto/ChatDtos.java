package com.berrychat.chat.dto;

import jakarta.validation.constraints.*;
import java.time.Instant;
import java.util.List;

public final class ChatDtos {
    public record UserItem(Long id, String username, int avatar) {}
    public record Open(@NotNull Long userId) {}
    public record ConversationItem(Long id, Long userId, String username, int avatar, String mood,
        Instant lastAt, long unread, boolean group, Long ownerId) {}
    public record NewGroup(@NotBlank @Size(max = 40) String name, @NotEmpty @Size(max = 30) List<Long> memberIds) {}
    public record Send(@NotNull Long conversationId, @NotBlank @Size(max = 2000) String text, Long replyTo) {}
    public record MessageView(Long id, Long conversationId, Long senderId, String text, Instant createdAt,
        boolean edited, boolean file, String fileType, boolean deleted, String status,
        Long replyTo, String replyText, java.util.Map<Long, String> reactions, String senderName, int senderAvatar) {}
    public record React(@NotBlank @Size(max = 8) String emoji) {}
    public record Receipt(Long conversationId, java.util.Map<Long, String> statuses) {}
    public record Edit(@NotBlank @Size(max = 2000) String text) {}
    public record Typing(Long conversationId) {}
    public record Download(byte[] data, String name, String type) {}
    public record Delivery(MessageView message, List<Long> recipients) {}
}
