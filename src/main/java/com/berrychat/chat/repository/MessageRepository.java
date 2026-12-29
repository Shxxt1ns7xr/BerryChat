package com.berrychat.chat.repository;

import com.berrychat.chat.entity.Message;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MessageRepository extends JpaRepository<Message, Long> {
    List<Message> findTop50ByConversationIdAndIdLessThanOrderByIdDesc(Long conversationId, Long before);
    List<Message> findByConversationId(Long conversationId);
    java.util.Optional<Message> findTopByConversationIdOrderByIdDesc(Long conversationId);
    List<Message> findTop60ByConversationIdInAndAttachmentTypeStartingWithAndContentNotOrderByIdDesc(List<Long> ids, String type, String content);
    List<Message> findBySenderId(Long senderId);
    @org.springframework.data.jpa.repository.Query("select m from Message m join m.reactions r where key(r) = ?1")
    List<Message> findReactedBy(Long userId);
    void deleteByConversationId(Long conversationId);
}
