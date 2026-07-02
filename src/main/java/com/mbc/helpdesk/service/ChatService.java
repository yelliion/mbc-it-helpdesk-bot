package com.mbc.helpdesk.service;

import com.mbc.helpdesk.domain.KnowledgeDocument;
import com.mbc.helpdesk.dto.ChatResponse;
import com.mbc.helpdesk.dto.SourceDto;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ChatService {

    private static final String SYSTEM_INSTRUCTION =
            "당신은 MBC 사내 정보시스템/그룹웨어 IT 헬프데스크 챗봇입니다. " +
            "아래 제공되는 [참고 문서]만 근거로 답변하세요. 참고 문서에 없는 내용은 추측하지 말고 " +
            "\"사내 규정 문서에서 확인되지 않습니다. IT지원팀(내선 1234)으로 문의해주세요\"라고 답하세요. " +
            "답변은 한국어로, 간결하고 실무자가 바로 실행할 수 있는 절차 위주로 작성하세요.";

    private final RagService ragService;
    private final GeminiClient geminiClient;
    private final PiiMaskingService piiMaskingService;

    public ChatService(RagService ragService, GeminiClient geminiClient, PiiMaskingService piiMaskingService) {
        this.ragService = ragService;
        this.geminiClient = geminiClient;
        this.piiMaskingService = piiMaskingService;
    }

    public ChatResponse ask(String question, String department) {
        List<RagService.ScoredDocument> retrieved = ragService.retrieve(question, department);

        StringBuilder context = new StringBuilder();
        List<SourceDto> sources = new ArrayList<>();
        int i = 1;
        for (RagService.ScoredDocument scored : retrieved) {
            KnowledgeDocument doc = scored.getDocument();
            // 사내 문서에 담긴 연락처 등 민감정보는 외부 LLM API로 나가기 전에 마스킹한다.
            String maskedContent = piiMaskingService.mask(doc.getContent());
            context.append("[참고 문서 ").append(i).append("] ").append(doc.getTitle())
                    .append("\n").append(maskedContent).append("\n\n");

            String excerpt = maskedContent.length() > 120 ? maskedContent.substring(0, 120) + "..." : maskedContent;
            sources.add(new SourceDto(doc.getTitle(), doc.getDepartment(), excerpt, scored.getScore()));
            i++;
        }

        if (retrieved.isEmpty()) {
            context.append("(권한 범위 내에서 관련 문서를 찾지 못했습니다.)");
        }

        String maskedQuestion = piiMaskingService.mask(question);
        String prompt = context + "\n[질문]\n" + maskedQuestion;

        String answer = geminiClient.generate(SYSTEM_INSTRUCTION, prompt);
        return new ChatResponse(answer, sources);
    }
}
