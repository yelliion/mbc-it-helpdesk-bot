package com.mbc.helpdesk.domain;

import javax.persistence.*;
import java.time.LocalDateTime;

/**
 * 사내 규정/매뉴얼/공지사항 한 건.
 * department 가 "ALL" 이면 전 부서 공개, 그 외에는 해당 부서에서만 검색 대상에 포함된다.
 * embeddingCsv 는 Gemini 임베딩 API 결과(float 배열)를 콤마로 이어붙여 저장한 값이다.
 */
@Entity
@Table(name = "knowledge_document")
public class KnowledgeDocument {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(nullable = false, length = 30)
    private String department;

    @Lob
    @Column(nullable = false)
    private String content;

    @Lob
    private String embeddingCsv;

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    protected KnowledgeDocument() {
        // JPA
    }

    public KnowledgeDocument(String title, String department, String content) {
        this.title = title;
        this.department = department;
        this.content = content;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDepartment() {
        return department;
    }

    public String getContent() {
        return content;
    }

    public String getEmbeddingCsv() {
        return embeddingCsv;
    }

    public void setEmbeddingCsv(String embeddingCsv) {
        this.embeddingCsv = embeddingCsv;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public double[] embeddingAsArray() {
        if (embeddingCsv == null || embeddingCsv.isBlank()) {
            return new double[0];
        }
        String[] parts = embeddingCsv.split(",");
        double[] vector = new double[parts.length];
        for (int i = 0; i < parts.length; i++) {
            vector[i] = Double.parseDouble(parts[i]);
        }
        return vector;
    }
}
