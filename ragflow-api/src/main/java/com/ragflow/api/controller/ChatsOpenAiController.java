package com.ragflow.api.controller;

import com.ragflow.api.common.ApiKeyAuth;
import com.ragflow.api.common.RagflowException;
import com.ragflow.api.domain.ChatMeta;
import com.ragflow.api.service.ChatService;
import com.ragflow.api.service.RagService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/chats_openai")
public class ChatsOpenAiController {

    private final ApiKeyAuth apiKeyAuth;
    private final ChatService chatService;
    private final RagService ragService;

    public ChatsOpenAiController(ApiKeyAuth apiKeyAuth, ChatService chatService, RagService ragService) {
        this.apiKeyAuth = apiKeyAuth;
        this.chatService = chatService;
        this.ragService = ragService;
    }

    @PostMapping(value = "/{chat_id}/chat/completions", consumes = MediaType.APPLICATION_JSON_VALUE)
    public Map<String, Object> createChatCompletion(@PathVariable("chat_id") String chatId,
                                                      @RequestBody ChatCompletionRequest req,
                                                      HttpServletRequest request) {
        apiKeyAuth.validate(request);

        if (req == null || req.messages == null || req.messages.isEmpty()) {
            throw new RagflowException(400, "messages is required");
        }
        if (Boolean.TRUE.equals(req.stream)) {
            throw new RagflowException(400, "stream=true is not supported in this phase");
        }

        ChatMeta chat = chatService.getChatOrThrow(chatId);
        String question = lastUserQuestion(req.messages);

        boolean includeReference = req.extra_body != null
                && Boolean.TRUE.equals(req.extra_body.reference)
                && req.extra_body.reference_metadata != null
                && Boolean.TRUE.equals(req.extra_body.reference_metadata.include);

        RagService.RagAnswer ragAnswer = ragService.answerWithReference(chat.getDatasetIds(), question);
        String answer = ragAnswer.answer();

        Map<String, Object> message = new HashMap<>();
        message.put("role", "assistant");
        message.put("content", answer);

        if (includeReference) {
            message.put("reference", Map.of("chunks", toReferenceChunksMap(ragAnswer.referenceChunks())));
        }

        long created = Instant.now().getEpochSecond();
        String id = "chatcmpl-" + UUID.randomUUID().toString().replace("-", "");

        Map<String, Object> choice = new HashMap<>();
        choice.put("index", 0);
        choice.put("finish_reason", "stop");
        choice.put("logprobs", null);
        choice.put("message", message);

        Map<String, Object> resp = new HashMap<>();
        resp.put("id", id);
        resp.put("object", "chat.completion");
        resp.put("created", created);
        resp.put("model", ragAnswer.model());
        resp.put("choices", List.of(choice));
        resp.put("usage", null);

        return resp;
    }

    private String lastUserQuestion(List<ChatCompletionRequest.ChatMessage> messages) {
        for (int i = messages.size() - 1; i >= 0; i--) {
            var m = messages.get(i);
            if (m != null && "user".equalsIgnoreCase(m.role)) {
                if (m.content == null || m.content.isBlank()) {
                    continue;
                }
                return m.content;
            }
        }
        throw new RagflowException(102, "The last content of this conversation is not from user.");
    }

    private Map<String, Object> toReferenceChunksMap(List<RagService.ReferenceChunk> chunks) {
        Map<String, Object> map = new HashMap<>();
        for (int i = 0; i < chunks.size(); i++) {
            RagService.ReferenceChunk c = chunks.get(i);
            Map<String, Object> chunk = new HashMap<>();
            chunk.put("id", c.chunkId());
            chunk.put("content", c.content());
            chunk.put("document_id", c.documentId());
            chunk.put("document_name", c.documentName());
            map.put(String.valueOf(i), chunk);
        }
        return map;
    }

    public static class ChatCompletionRequest {
        public String model;
        public List<ChatMessage> messages;
        public Boolean stream;
        public ExtraBody extra_body;

        public static class ChatMessage {
            public String role;
            public String content;
        }

        public static class ExtraBody {
            public Boolean reference;
            public ReferenceMetadata reference_metadata;
        }

        public static class ReferenceMetadata {
            public Boolean include;
        }
    }
}

