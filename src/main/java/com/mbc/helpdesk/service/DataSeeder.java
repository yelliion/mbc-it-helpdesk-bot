package com.mbc.helpdesk.service;

import com.mbc.helpdesk.domain.KnowledgeDocument;
import com.mbc.helpdesk.repository.KnowledgeDocumentRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * 데모용 사내 규정/매뉴얼 샘플 데이터를 최초 1회 적재한다.
 * 임베딩은 여기서 계산하지 않는다 (API 키 없이도 앱이 기동되도록 하기 위함) —
 * 첫 검색 시 RagService 가 지연 계산해서 채워 넣는다.
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private final KnowledgeDocumentRepository repository;

    public DataSeeder(KnowledgeDocumentRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {
        if (repository.count() > 0) {
            return;
        }

        repository.save(new KnowledgeDocument(
                "재택근무 신청 절차", "ALL",
                "재택근무는 그룹웨어 > 근태관리 > 재택근무 신청 메뉴에서 전날 18시까지 신청해야 합니다. " +
                        "팀장 승인 후 확정되며, 주 2회까지 사용 가능합니다. 승인 전 재택은 무단결근으로 처리될 수 있습니다."));

        repository.save(new KnowledgeDocument(
                "연차 사용 규정", "ALL",
                "연차는 입사일 기준으로 매년 재산정되며, 그룹웨어 > 근태관리 > 휴가신청에서 신청합니다. " +
                        "반차는 0.5일로 처리되고, 사용하지 않은 연차는 최대 5일까지 다음 해로 이월 가능합니다."));

        repository.save(new KnowledgeDocument(
                "IT 자산(노트북/모니터) 대여 및 반납 절차", "IT",
                "신규 입사자 또는 장비 교체가 필요한 경우 IT지원팀 그룹웨어 게시판에 자산신청서를 등록합니다. " +
                        "대여 기간은 최대 3년이며, 퇴사 또는 부서이동 시 5영업일 이내 반납해야 합니다. " +
                        "문의: IT지원팀 김민준 대리 (내선 1234, 010-2345-6789, minjun.kim@mbc.co.kr)"));

        repository.save(new KnowledgeDocument(
                "사내 VPN 접속 및 비밀번호 초기화 방법", "IT",
                "사내망 VPN은 GlobalProtect 클라이언트로 접속하며, 사번과 그룹웨어 비밀번호를 그대로 사용합니다. " +
                        "비밀번호를 잊은 경우 IT 헬프데스크(내선 1234)로 전화하거나 그룹웨어 로그인 화면의 " +
                        "'비밀번호 찾기'에서 본인 인증 후 초기화할 수 있습니다."));

        repository.save(new KnowledgeDocument(
                "그룹웨어 전자결재 승인 라인 설정 가이드", "ALL",
                "전자결재 기안 시 결재라인은 기본적으로 팀장 → 본부장 순으로 자동 설정됩니다. " +
                        "특정 건에 대해 결재라인을 변경하려면 기안 화면에서 '결재선 변경' 버튼을 눌러 " +
                        "합의자/참조자를 추가하거나 순서를 조정할 수 있습니다."));

        repository.save(new KnowledgeDocument(
                "출장비 정산 규정", "GENERAL",
                "출장 종료 후 7일 이내에 그룹웨어 > 경비관리 > 출장비정산에서 신청해야 합니다. " +
                        "교통비/숙박비는 영수증 첨부가 필수이며, 식비는 일 3만원 한도 내에서 영수증 없이 정액 처리됩니다."));

        repository.save(new KnowledgeDocument(
                "개인정보 처리방침 - 사내 시스템 취급 기준", "ALL",
                "사내 시스템에서 취급하는 임직원 개인정보(연락처, 주민등록번호 등)는 외부 시스템이나 " +
                        "외부 API로 전송하기 전 반드시 마스킹 처리해야 합니다. 예시 문의처: 개인정보보호팀 박서연 과장 " +
                        "(010-9876-5432, seoyeon.park@mbc.co.kr). 위반 시 사내 정보보안 규정에 따라 징계 대상이 될 수 있습니다."));

        repository.save(new KnowledgeDocument(
                "신규 입사자 계정 발급 절차", "HR",
                "신규 입사자는 입사 3영업일 전 인사팀이 IT지원팀에 계정발급요청서를 전달하며, " +
                        "그룹웨어/이메일/사내메신저 계정이 입사일 오전 9시 이전에 일괄 생성됩니다. " +
                        "초기 비밀번호는 입사자 개인 휴대폰으로 SMS 발송됩니다."));

        repository.save(new KnowledgeDocument(
                "사내 회의실 예약 시스템 사용법", "ALL",
                "회의실 예약은 그룹웨어 > 일정관리 > 회의실 예약 메뉴에서 가능하며, " +
                        "최대 2주 전부터 예약할 수 있습니다. 예약 후 10분간 미입실 시 자동 취소되며 " +
                        "다른 사용자가 예약할 수 있게 됩니다."));

        repository.save(new KnowledgeDocument(
                "보안 인시던트 신고 절차", "IT",
                "피싱 메일 수신, 악성코드 감염 의심, 사내 정보 유출 정황 등을 발견하면 " +
                        "즉시 정보보안팀 비상연락망(내선 1900)으로 신고하고, 그룹웨어 > 보안 > 인시던트 신고 게시판에 " +
                        "발생 시각과 정황을 기록해야 합니다. PC는 네트워크 연결을 유지한 채 조치를 기다려야 합니다."));
    }
}
