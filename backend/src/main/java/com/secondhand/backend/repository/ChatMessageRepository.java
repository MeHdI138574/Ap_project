package com.secondhand.backend.repository;

import com.secondhand.backend.entity.ChatMessage;
import com.secondhand.backend.entity.Conversation;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {
    List<ChatMessage> findByConversationOrderBySentAtAsc(Conversation conversation);
    ChatMessage findTopByConversationOrderBySentAtDesc(Conversation conversation);
}
