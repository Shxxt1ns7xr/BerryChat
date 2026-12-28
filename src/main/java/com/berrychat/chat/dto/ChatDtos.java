package com.berrychat.chat.dto;

import jakarta.validation.constraints.*;
import java.time.Instant;
import java.util.List;

public final class ChatDtos {
    public record UserItem(Long id, String username, int avatar) {}
    public record Open(@NotNull Long userId) {}
    public record ConversationItem(Long id, Long userId, String username, int avatar, String mood,
        Instant lastAt, long unread) {}
    public record Send(@NotNull Long conversationId, @NotBlank @Size(max = 2000) String text) {}
    public record MessageView(Long id, Long conversationId, Long senderId, String text, Instant createdAt,
        boolean edited, boolean file, String fileType, boolean deleted, String status) {}
    public record Receipt(Long conversationId, List<Long> ids, String status) {}
    public record Edit(@NotBlank @Size(max = 2000) String text) {}
    public record Typing(Long conversationId) {}
    public record Download(java.nio.file.Path path, String name, String type) {}
    public record Delivery(MessageView message, List<Long> recipients) {}
}
