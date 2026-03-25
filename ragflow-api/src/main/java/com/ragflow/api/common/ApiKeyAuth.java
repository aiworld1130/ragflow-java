package com.ragflow.api.common;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class ApiKeyAuth {

    @Value("${ragflow.api-key:}")
    private String apiKey;

    public void validate(HttpServletRequest request) {
        if (apiKey == null || apiKey.isBlank()) {
            // 未配置时不鉴权（便于本地开发）
            return;
        }

        String auth = request.getHeader("Authorization");
        if (auth == null || !auth.startsWith("Bearer ")) {
            throw new IllegalArgumentException("Missing Authorization header");
        }

        String bearer = auth.substring("Bearer ".length()).trim();
        if (!apiKey.equals(bearer)) {
            throw new IllegalArgumentException("Invalid API key");
        }
    }
}

