package com.minehaul.chat.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "chatMessages")
public class ChatMessage {

    @Id
    private String id;

    @Indexed
    private String senderId;

    @Indexed
    private String receiverId;

    @Indexed
    private String contractId;

    private String messageType; // TEXT, VOICE

    private String textContent;

    private String voiceNoteUrl;

    private String transcript; // Auto-transcribed text from voice

    @Builder.Default
    private String language = "en"; // en, tw, ha, pcm (pidgin)

    private Integer durationSeconds; // For voice notes

    @Builder.Default
    private Boolean read = false;

    @CreatedDate
    private LocalDateTime createdAt;
}

