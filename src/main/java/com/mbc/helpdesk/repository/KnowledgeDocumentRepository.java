package com.mbc.helpdesk.repository;

import com.mbc.helpdesk.domain.KnowledgeDocument;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface KnowledgeDocumentRepository extends JpaRepository<KnowledgeDocument, Long> {

    List<KnowledgeDocument> findByDepartmentInIgnoreCase(List<String> departments);
}
