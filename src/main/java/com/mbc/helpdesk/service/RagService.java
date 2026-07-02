package com.mbc.helpdesk.service;

import com.mbc.helpdesk.domain.KnowledgeDocument;
import com.mbc.helpdesk.repository.KnowledgeDocumentRepository;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 질문을 임베딩하고, 요청 부서 권한 범위 내 문서들과 코사인 유사도를 비교해
 * 상위 K개를 검색해오는 검색(Retrieval) 담당 서비스.
 */
@Service
public class RagService {

    private static final int TOP_K = 3;

    private final KnowledgeDocumentRepository repository;
    private final GeminiClient geminiClient;

    public RagService(KnowledgeDocumentRepository repository, GeminiClient geminiClient) {
        this.repository = repository;
        this.geminiClient = geminiClient;
    }

    public List<ScoredDocument> retrieve(String question, String department) {
        List<String> allowedDepartments = "ALL".equalsIgnoreCase(department)
                ? Arrays.asList("ALL", "HR", "IT", "GENERAL")
                : Arrays.asList("ALL", department.toUpperCase());

        List<KnowledgeDocument> candidates = repository.findByDepartmentInIgnoreCase(allowedDepartments);
        if (candidates.isEmpty()) {
            return List.of();
        }

        // 아직 임베딩이 계산되지 않은 문서(최초 seed 직후)는 여기서 지연 계산 후 저장한다.
        for (KnowledgeDocument doc : candidates) {
            if (doc.getEmbeddingCsv() == null || doc.getEmbeddingCsv().isBlank()) {
                double[] vector = geminiClient.embed(doc.getContent());
                doc.setEmbeddingCsv(toCsv(vector));
                repository.save(doc);
            }
        }

        double[] queryVector = geminiClient.embed(question);

        return candidates.stream()
                .map(doc -> new ScoredDocument(doc, cosineSimilarity(queryVector, doc.embeddingAsArray())))
                .sorted(Comparator.comparingDouble(ScoredDocument::getScore).reversed())
                .limit(TOP_K)
                .collect(Collectors.toList());
    }

    private double cosineSimilarity(double[] a, double[] b) {
        if (a.length == 0 || b.length == 0 || a.length != b.length) {
            return 0.0;
        }
        double dot = 0.0;
        double normA = 0.0;
        double normB = 0.0;
        for (int i = 0; i < a.length; i++) {
            dot += a[i] * b[i];
            normA += a[i] * a[i];
            normB += b[i] * b[i];
        }
        if (normA == 0.0 || normB == 0.0) {
            return 0.0;
        }
        return dot / (Math.sqrt(normA) * Math.sqrt(normB));
    }

    private String toCsv(double[] vector) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < vector.length; i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(vector[i]);
        }
        return sb.toString();
    }

    public static class ScoredDocument {
        private final KnowledgeDocument document;
        private final double score;

        public ScoredDocument(KnowledgeDocument document, double score) {
            this.document = document;
            this.score = score;
        }

        public KnowledgeDocument getDocument() {
            return document;
        }

        public double getScore() {
            return score;
        }
    }
}
