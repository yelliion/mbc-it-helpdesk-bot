package com.mbc.helpdesk.web;

import com.mbc.helpdesk.service.ApiKeyHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class ConfigController {

    private final ApiKeyHolder apiKeyHolder;

    public ConfigController(ApiKeyHolder apiKeyHolder) {
        this.apiKeyHolder = apiKeyHolder;
    }

    @GetMapping("/status")
    public Map<String, Boolean> status() {
        return Map.of("configured", apiKeyHolder.isConfigured());
    }

    @PostMapping("/config")
    public Map<String, Boolean> configure(@RequestBody Map<String, String> body) {
        String apiKey = body.get("apiKey");
        apiKeyHolder.setApiKey(apiKey == null ? "" : apiKey.trim());
        return Map.of("configured", apiKeyHolder.isConfigured());
    }
}
