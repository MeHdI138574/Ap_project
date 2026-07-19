package com.ap.SecondHandBackend.repository;

import com.ap.SecondHandBackend.entity.Conversation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ConversationRepository extends JpaRepository<Conversation, Long> {

    List<Conversation> findByBuyerId(Long buyerId);

    List<Conversation> findBySellerId(Long sellerId);

    boolean existsByBuyerIdAndSellerIdAndAdvertisementId(
            Long buyerId,
            Long sellerId,
            Long advertisementId
    );
}