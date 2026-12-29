package com.berrychat.chat.repository;

import com.berrychat.chat.entity.MessageReadStatus;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MessageReadStatusRepository extends JpaRepository<MessageReadStatus, Long> {
    List<MessageReadStatus> findByMessageId(Long messageId);
    List<MessageReadStatus> findByUserIdAndMessageConversationIdAndDeliveredAtIsNull(Long userId, Long conversationId);
    List<MessageReadStatus> findByUserIdAndMessageConversationIdAndReadAtIsNull(Long userId, Long conversationId);
    long countByUserIdAndMessageConversationIdAndReadAtIsNull(Long userId, Long conversationId);
    void deleteByUserId(Long userId);
    void deleteByMessageId(Long messageId);
    void deleteByMessageConversationId(Long conversationId);
}
