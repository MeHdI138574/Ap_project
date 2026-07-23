package com.secondhand.backend.controller;

import com.secondhand.backend.dto.request.MessageRequest;
import com.secondhand.backend.dto.request.StartConversationRequest;
import com.secondhand.backend.dto.response.ConversationResponse;
import com.secondhand.backend.dto.response.MessageResponse;
import com.secondhand.backend.security.CurrentUserProvider;
import com.secondhand.backend.service.ChatService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/chats")
public class ChatController {

    private final ChatService chatService;
    private final CurrentUserProvider currentUserProvider;

    public ChatController(ChatService chatService, CurrentUserProvider currentUserProvider) {
        this.chatService = chatService;
        this.currentUserProvider = currentUserProvider;
    }

    @GetMapping
    public List<ConversationResponse> myConversations() {
        return chatService.myConversations(currentUserProvider.getCurrentUser());
    }

    @PostMapping
    public ConversationResponse start(@Valid @RequestBody StartConversationRequest req) {
        return chatService.startConversation(currentUserProvider.getCurrentUser(), req);
    }

    @GetMapping("/{id}/messages")
    public List<MessageResponse> messages(@PathVariable Long id) {
        return chatService.getMessages(currentUserProvider.getCurrentUser(), id);
    }

    @PostMapping("/{id}/messages")
    public MessageResponse sendMessage(@PathVariable Long id, @Valid @RequestBody MessageRequest req) {
        return chatService.sendMessage(currentUserProvider.getCurrentUser(), id, req);
    }
}
