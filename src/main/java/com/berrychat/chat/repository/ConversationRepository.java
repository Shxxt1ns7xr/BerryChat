package com.berrychat.chat.repository;

import com.berrychat.chat.entity.Conversation;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ConversationRepository extends JpaRepository<Conversation, Long> {
    Optional<Conversation> findByPairKey(String pairKey);
}
