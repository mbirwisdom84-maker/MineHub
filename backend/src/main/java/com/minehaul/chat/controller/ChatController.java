package com.minehaul.chat.controller;

import com.minehaul.chat.model.ChatMessage;
import com.minehaul.chat.service.ChatService;
import com.minehaul.common.dto.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/chat")
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;

    @PostMapping("/text")
    public ResponseEntity<ApiResponse<ChatMessage>> sendTextMessage(
            @RequestBody Map<String, String> messageData,
            Authentication authentication) {
        String senderId = authentication.getPrincipal().toString();
        ChatMessage message = chatService.sendTextMessage(
                senderId,
                messageData.get("receiverId"),
                messageData.get("contractId"),
                messageData.get("text"),
                messageData.get("language"));
        return ResponseEntity.ok(ApiResponse.success("Message sent", message));
    }

    @PostMapping(value = "/voice", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<ChatMessage>> sendVoiceMessage(
            @RequestParam("voiceFile") MultipartFile voiceFile,
            @RequestParam("receiverId") String receiverId,
            @RequestParam("contractId") String contractId,
            @RequestParam(value = "language", defaultValue = "en") String language,
            Authentication authentication) throws IOException {
        String senderId = authentication.getPrincipal().toString();
        ChatMessage message = chatService.sendVoiceMessage(
                senderId, receiverId, contractId, voiceFile, language);
        return ResponseEntity.ok(ApiResponse.success("Voice message sent", message));
    }

    @GetMapping("/conversation/{contractId}")
    public ResponseEntity<ApiResponse<List<ChatMessage>>> getConversation(
            @PathVariable String contractId) {
        List<ChatMessage> messages = chatService.getConversation(contractId);
        return ResponseEntity.ok(ApiResponse.success("Conversation retrieved", messages));
    }

    @GetMapping("/unread")
    public ResponseEntity<ApiResponse<Long>> getUnreadCount(Authentication authentication) {
        String userId = authentication.getPrincipal().toString();
        long count = chatService.getUnreadCount(userId);
        return ResponseEntity.ok(ApiResponse.success("Unread count retrieved", count));
    }

    @PatchMapping("/{messageId}/read")
    public ResponseEntity<ApiResponse<Void>> markAsRead(@PathVariable String messageId) {
        chatService.markAsRead(messageId);
        return ResponseEntity.ok(ApiResponse.success("Message marked as read", null));
    }
}

