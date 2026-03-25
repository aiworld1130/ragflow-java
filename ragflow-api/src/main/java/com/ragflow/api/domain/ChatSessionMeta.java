package com.ragflow.api.domain;

public class ChatSessionMeta {
    private String id;
    private String chatId;
    private String name;

    public ChatSessionMeta() {
    }

    public ChatSessionMeta(String id, String chatId, String name) {
        this.id = id;
        this.chatId = chatId;
        this.name = name;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getChatId() {
        return chatId;
    }

    public void setChatId(String chatId) {
        this.chatId = chatId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}

