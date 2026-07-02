package com.mbc.helpdesk.web;

import com.mbc.helpdesk.domain.KnowledgeDocument;
import com.mbc.helpdesk.repository.KnowledgeDocumentRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {

    private final KnowledgeDocumentRepository repository;

    public DocumentController(KnowledgeDocumentRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<Map<String, String>> list() {
        return repository.findAll().stream()
                .map(this::toSummary)
                .collect(Collectors.toList());
    }

    private Map<String, String> toSummary(KnowledgeDocument doc) {
        return Map.of(
                "title", doc.getTitle(),
                "department", doc.getDepartment()
        );
    }
}
