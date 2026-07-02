package com.mbc.helpdesk.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Gemini API 키를 메모리에서만 보관한다. 환경변수 GEMINI_API_KEY 로 기동 시 주입되지만,
 * 로컬 데모 편의를 위해 웹 화면에서 즉석으로 입력/교체할 수도 있게 한다 (디스크 저장 없음).
 */
@Component
public class ApiKeyHolder {

    private volatile String apiKey;

    public ApiKeyHolder(@Value("${gemini.api-key}") String initialApiKey) {
        this.apiKey = initialApiKey;
    }

    public String getApiKey() {
        return apiKey;
    }

    public void setApiKey(String apiKey) {
        this.apiKey = apiKey;
    }

    public boolean isConfigured() {
        return apiKey != null && !apiKey.isBlank();
    }
}
