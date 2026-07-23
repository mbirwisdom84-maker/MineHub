package com.minehaul.chat.repository;

import com.minehaul.chat.model.ChatMessage;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChatMessageRepository extends MongoRepository<ChatMessage, String> {
    List<ChatMessage> findByContractIdOrderByCreatedAtAsc(String contractId);
    List<ChatMessage> findBySenderIdAndReceiverIdOrderByCreatedAtAsc(String senderId, String receiverId);
    long countByReceiverIdAndReadFalse(String receiverId);
}

