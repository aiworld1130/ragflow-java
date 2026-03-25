package com.ragflow.api.service;

import com.ragflow.api.common.IdUtil;
import com.ragflow.api.domain.ChatMeta;
import com.ragflow.api.domain.ChatSessionMeta;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class ChatService {

    private final Map<String, ChatMeta> chatById = new ConcurrentHashMap<>();
    private final Map<String, ChatSessionMeta> sessionById = new ConcurrentHashMap<>();

    public ChatMeta createChat(List<String> datasetIds, String name) {
        String id = IdUtil.newId();
        ChatMeta meta = new ChatMeta(id, name, datasetIds);
        chatById.put(id, meta);
        return meta;
    }

    public ChatMeta getChatOrThrow(String chatId) {
        ChatMeta meta = chatById.get(chatId);
        if (meta == null) {
            throw new IllegalArgumentException("Invalid Chat ID");
        }
        return meta;
    }

    public ChatSessionMeta createSession(String chatId, String name) {
        // 要求 chatId 存在（更贴近真实行为）
        getChatOrThrow(chatId);

        String id = IdUtil.newId();
        ChatSessionMeta session = new ChatSessionMeta(id, chatId, name);
        sessionById.put(id, session);
        return session;
    }
}

