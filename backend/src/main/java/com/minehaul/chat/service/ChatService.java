package com.minehaul.chat.service;

import com.minehaul.chat.model.ChatMessage;
import com.minehaul.chat.repository.ChatMessageRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChatService {

    private final ChatMessageRepository chatMessageRepository;

    public ChatMessage sendTextMessage(String senderId, String receiverId, String contractId, String text, String language) {
        ChatMessage message = ChatMessage.builder()
                .senderId(senderId)
                .receiverId(receiverId)
                .contractId(contractId)
                .messageType("TEXT")
                .textContent(text)
                .language(language != null ? language : "en")
                .read(false)
                .createdAt(LocalDateTime.now())
                .build();

        message = chatMessageRepository.save(message);
        log.info("Text message sent: {} from {} to {}", message.getId(), senderId, receiverId);
        return message;
    }

    public ChatMessage sendVoiceMessage(String senderId, String receiverId, String contractId,
                                         MultipartFile voiceFile, String language) throws IOException {
        // Save voice file to disk (in production, upload to MinIO/S3)
        String fileName = "voice_" + UUID.randomUUID().toString().substring(0, 8) + ".ogg";
        String uploadDir = "./uploads/voice/";
        Path uploadPath = Paths.get(uploadDir);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }
        Path filePath = uploadPath.resolve(fileName);
        Files.copy(voiceFile.getInputStream(), filePath);

        // Mock transcription based on language
        String transcript = mockTranscription(voiceFile.getOriginalFilename(), language);

        ChatMessage message = ChatMessage.builder()
                .senderId(senderId)
                .receiverId(receiverId)
                .contractId(contractId)
                .messageType("VOICE")
                .voiceNoteUrl("/uploads/voice/" + fileName)
                .transcript(transcript)
                .language(language != null ? language : "en")
                .durationSeconds(30) // Mock duration
                .read(false)
                .createdAt(LocalDateTime.now())
                .build();

        message = chatMessageRepository.save(message);
        log.info("Voice message sent: {} from {} to {}, transcript: {}", message.getId(), senderId, receiverId, transcript);
        return message;
    }

    public List<ChatMessage> getConversation(String contractId) {
        return chatMessageRepository.findByContractIdOrderByCreatedAtAsc(contractId);
    }

    public List<ChatMessage> getDirectMessages(String userId1, String userId2) {
        return chatMessageRepository.findBySenderIdAndReceiverIdOrderByCreatedAtAsc(userId1, userId2);
    }

    public long getUnreadCount(String receiverId) {
        return chatMessageRepository.countByReceiverIdAndReadFalse(receiverId);
    }

    public void markAsRead(String messageId) {
        chatMessageRepository.findById(messageId).ifPresent(msg -> {
            msg.setRead(true);
            chatMessageRepository.save(msg);
        });
    }

    private String mockTranscription(String filename, String language) {
        // Mock: In production, this would call a speech-to-text API
        return switch (language != null ? language : "en") {
            case "tw" -> "Mema wo kwan (Mock Twi transcription)";
            case "ha" -> "Ina ba ku (Mock Hausa transcription)";
            case "pcm" -> "I don send di goods o (Mock Pidgin transcription)";
            default -> "I have loaded the ore at the mining site (Mock English transcription)";
        };
    }
}

