package com.ap.SecondHandBackend.controller;


import com.ap.SecondHandBackend.dto.response.ChatMessageResponse;
import com.ap.SecondHandBackend.dto.response.ConversationResponse;
import com.ap.SecondHandBackend.entity.Conversation;
import com.ap.SecondHandBackend.security.UserPrincipal;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/api/conversations")
@RequiredArgsConstructor
public class ConversationController {


    private final ConversationService conversationService;




    @PostMapping
    public ResponseEntity<ChatMessageResponse> start(
            @Valid @RequestBody StartConversationRequest request,
            @AuthenticationPrincipal UserPrincipal principal
    ){


        ChatMessage message =
                conversationService.startOrContinue(
                        principal.getUser(),
                        request.getAdvertisementId(),
                        request.getContent()
                );


        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(toMessageResponse(message));

    }






    @GetMapping
    public ResponseEntity<List<ConversationResponse>> getMyConversations(
            @AuthenticationPrincipal UserPrincipal principal
    ){


        List<Conversation> conversations =
                conversationService.getForUser(
                        principal.getId()
                );


        return ResponseEntity.ok(
                conversations.stream()
                        .map(this::toConversationResponse)
                        .toList()
        );

    }







    @GetMapping("/{id}/messages")
    public ResponseEntity<List<ChatMessageResponse>> getMessages(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal principal
    ){


        List<ChatMessage> messages =
                conversationService.getMessages(
                        id,
                        principal.getUser()
                );


        return ResponseEntity.ok(
                messages.stream()
                        .map(this::toMessageResponse)
                        .toList()
        );

    }







    @PostMapping("/{id}/messages")
    public ResponseEntity<ChatMessageResponse> sendMessage(
            @PathVariable Long id,
            @Valid @RequestBody ChatMessageRequest request,
            @AuthenticationPrincipal UserPrincipal principal
    ){


        ChatMessage message =
                conversationService.sendMessageToConversation(
                        principal.getUser(),
                        id,
                        request.getContent()
                );


        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(toMessageResponse(message));

    }







    private ChatMessageResponse toMessageResponse(
            ChatMessage message
    ){

        return ChatMessageResponse.builder()
                .id(message.getId())
                .senderId(message.getSender().getId())
                .senderUsername(message.getSender().getUsername())
                .content(message.getContent())
                .sentAt(message.getSentAt())
                .build();

    }







    private ConversationResponse toConversationResponse(
            Conversation conversation
    ){


        ChatMessage last =
                conversationService.getLastMessage(
                        conversation.getId()
                );



        return ConversationResponse.builder()
                .id(conversation.getId())

                .advertisementId(
                        conversation.getAdvertisement().getId()
                )

                .advertisementTitle(
                        conversation.getAdvertisement().getTitle()
                )


                .buyerId(
                        conversation.getBuyer().getId()
                )

                .buyerUsername(
                        conversation.getBuyer().getUsername()
                )


                .sellerId(
                        conversation.getSeller().getId()
                )

                .sellerUsername(
                        conversation.getSeller().getUsername()
                )


                .lastMessage(
                        last != null
                                ? last.getContent()
                                : null
                )


                .lastMessageAt(
                        last != null
                                ? last.getSentAt()
                                : null
                )


                .createdAt(
                        conversation.getCreatedAt()
                )


                .build();

    }

}