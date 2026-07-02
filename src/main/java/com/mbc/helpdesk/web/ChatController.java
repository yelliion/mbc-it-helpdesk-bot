package com.mbc.helpdesk.web;

import com.mbc.helpdesk.dto.ChatRequest;
import com.mbc.helpdesk.dto.ChatResponse;
import com.mbc.helpdesk.service.ChatService;
import com.mbc.helpdesk.service.GeminiClient;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping("/chat")
    public ResponseEntity<?> chat(@RequestBody ChatRequest request) {
        if (request.getQuestion() == null || request.getQuestion().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "질문을 입력해주세요."));
        }
        String department = request.getDepartment() == null || request.getDepartment().isBlank()
                ? "ALL" : request.getDepartment();

        try {
            ChatResponse response = chatService.ask(request.getQuestion(), department);
            return ResponseEntity.ok(response);
        } catch (GeminiClient.GeminiApiException e) {
            HttpStatus status = e.getStatusCode() == 401 ? HttpStatus.UNAUTHORIZED : HttpStatus.BAD_GATEWAY;
            return ResponseEntity.status(status).body(Map.of("error", e.getMessage()));
        }
    }
}
