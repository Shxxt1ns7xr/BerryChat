package com.berrychat.chat.repository;

import com.berrychat.chat.entity.ConversationMember;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ConversationMemberRepository extends JpaRepository<ConversationMember, Long> {
    List<ConversationMember> findByUserId(Long userId);
    List<ConversationMember> findByConversationId(Long conversationId);
    boolean existsByConversationIdAndUserId(Long conversationId, Long userId);
    void deleteByConversationId(Long conversationId);
}
