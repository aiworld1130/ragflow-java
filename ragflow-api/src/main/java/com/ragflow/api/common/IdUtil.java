package com.ragflow.api.common;

import java.util.UUID;

public class IdUtil {
    public static String newId() {
        // RAGFlow 使用的通常是 32 位 hex（无连字符），这里用 UUID 去掉连字符近似对齐
        return UUID.randomUUID().toString().replace("-", "");
    }
}

