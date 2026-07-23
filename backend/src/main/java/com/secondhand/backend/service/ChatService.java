package com.secondhand.backend.service;

import com.secondhand.backend.dto.request.MessageRequest;
import com.secondhand.backend.dto.request.StartConversationRequest;
import com.secondhand.backend.dto.response.ConversationResponse;
import com.secondhand.backend.dto.response.MessageResponse;
import com.secondhand.backend.entity.Advertisement;
import com.secondhand.backend.entity.ChatMessage;
import com.secondhand.backend.entity.Conversation;
import com.secondhand.backend.entity.User;
import com.secondhand.backend.exception.ApiException;
import com.secondhand.backend.repository.ChatMessageRepository;
import com.secondhand.backend.repository.ConversationRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * منطق اصلی گفت‌وگو/چت بین خریدار و فروشنده.
 */
@Service
public class ChatService {

    private final ConversationRepository conversationRepository;
    private final ChatMessageRepository chatMessageRepository;
    private final AdvertisementService advertisementService;

    public ChatService(ConversationRepository conversationRepository,
                        ChatMessageRepository chatMessageRepository,
                        AdvertisementService advertisementService) {
        this.conversationRepository = conversationRepository;
        this.chatMessageRepository = chatMessageRepository;
        this.advertisementService = advertisementService;
    }

    public ConversationResponse startConversation(User buyer, StartConversationRequest req) {
        Advertisement ad = advertisementService.getEntity(req.advertisementId());
        User seller = ad.getOwner();

        if (seller.getId().equals(buyer.getId())) {
            throw new ApiException("نمی‌توانید با آگهی خودتان گفت‌وگو شروع کنید", HttpStatus.BAD_REQUEST);
        }

        Conversation conversation = conversationRepository
                .findByAdvertisementAndBuyerAndSeller(ad, buyer, seller)
                .orElseGet(() -> {
                    Conversation c = new Conversation();
                    c.setAdvertisement(ad);
                    c.setBuyer(buyer);
                    c.setSeller(seller);
                    return conversationRepository.save(c);
                });

        ChatMessage message = new ChatMessage();
        message.setConversation(conversation);
        message.setSender(buyer);
        message.setContent(req.message());
        chatMessageRepository.save(message);

        return toConversationResponse(conversation, buyer);
    }

    public MessageResponse sendMessage(User sender, Long conversationId, MessageRequest req) {
        Conversation conversation = getConversationForParticipant(sender, conversationId);

        ChatMessage message = new ChatMessage();
        message.setConversation(conversation);
        message.setSender(sender);
        message.setContent(req.content());
        ChatMessage saved = chatMessageRepository.save(message);

        return toMessageResponse(saved);
    }

    public List<MessageResponse> getMessages(User currentUser, Long conversationId) {
        Conversation conversation = getConversationForParticipant(currentUser, conversationId);
        return chatMessageRepository.findByConversationOrderBySentAtAsc(conversation).stream()
                .map(this::toMessageResponse)
                .toList();
    }

    public List<ConversationResponse> myConversations(User currentUser) {
        return conversationRepository.findByBuyerOrSeller(currentUser, currentUser).stream()
                .map(c -> toConversationResponse(c, currentUser))
                .toList();
    }

    private Conversation getConversationForParticipant(User user, Long conversationId) {
        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new ApiException("گفت‌وگو یافت نشد", HttpStatus.NOT_FOUND));
        boolean participant = conversation.getBuyer().getId().equals(user.getId())
                || conversation.getSeller().getId().equals(user.getId());
        if (!participant) {
            throw new ApiException("اجازه دسترسی به این گفت‌وگو را ندارید", HttpStatus.FORBIDDEN);
        }
        return conversation;
    }

    private ConversationResponse toConversationResponse(Conversation c, User currentUser) {
        User other = c.getBuyer().getId().equals(currentUser.getId()) ? c.getSeller() : c.getBuyer();
        ChatMessage last = chatMessageRepository.findTopByConversationOrderBySentAtDesc(c);
        return new ConversationResponse(
                c.getId(), c.getAdvertisement().getId(), c.getAdvertisement().getTitle(),
                other.getId(), other.getUsername(),
                last == null ? null : last.getContent(),
                last == null ? c.getCreatedAt() : last.getSentAt()
        );
    }

    private MessageResponse toMessageResponse(ChatMessage m) {
        return new MessageResponse(
                m.getId(), m.getConversation().getId(), m.getSender().getId(),
                m.getSender().getUsername(), m.getContent(), m.getSentAt()
        );
    }
}
