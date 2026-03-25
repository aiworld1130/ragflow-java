package com.ragflow.api.controller;

import com.ragflow.api.common.ApiKeyAuth;
import com.ragflow.api.common.ApiResponse;
import com.ragflow.api.domain.ChatMeta;
import com.ragflow.api.domain.ChatSessionMeta;
import com.ragflow.api.service.ChatService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/chats")
public class ChatsController {

    private final ApiKeyAuth apiKeyAuth;
    private final ChatService chatService;

    public ChatsController(ApiKeyAuth apiKeyAuth, ChatService chatService) {
        this.apiKeyAuth = apiKeyAuth;
        this.chatService = chatService;
    }

    @PostMapping
    public ApiResponse<Map<String, Object>> createChat(@RequestBody CreateChatRequest req, HttpServletRequest request) {
        apiKeyAuth.validate(request);
        if (req == null || req.dataset_ids == null || req.dataset_ids.isEmpty()) {
            throw new IllegalArgumentException("dataset_ids is required");
        }
        ChatMeta meta = chatService.createChat(req.dataset_ids, req.name);
        return ApiResponse.ok(Map.of(
                "id", meta.getId(),
                "name", meta.getName(),
                "dataset_ids", meta.getDatasetIds()
        ));
    }

    @PostMapping("/{chat_id}/sessions")
    public ApiResponse<Map<String, Object>> createSession(@PathVariable("chat_id") String chatId,
                                                           @RequestBody CreateSessionRequest req,
                                                           HttpServletRequest request) {
        apiKeyAuth.validate(request);
        String name = req == null ? null : req.name;
        ChatSessionMeta session = chatService.createSession(chatId, name);
        return ApiResponse.ok(Map.of(
                "id", session.getId(),
                "chat_id", session.getChatId(),
                "name", session.getName()
        ));
    }

    public static class CreateChatRequest {
        public List<String> dataset_ids;
        public String name;
    }

    public static class CreateSessionRequest {
        public String name;
    }
}

