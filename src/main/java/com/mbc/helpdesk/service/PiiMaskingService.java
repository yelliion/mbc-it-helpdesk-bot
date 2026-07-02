package com.mbc.helpdesk.service;

import org.springframework.stereotype.Service;

import java.util.regex.Pattern;

/**
 * 외부 LLM API로 나가는 텍스트에서 민감정보(휴대폰 번호, 주민등록번호, 이메일)를
 * 정규식으로 찾아 마스킹한다. 사내 문서에 담당자 연락처 등이 포함돼 있어도
 * 외부로는 마스킹된 형태만 전송되도록 하기 위한 최소한의 보안 장치.
 */
@Service
public class PiiMaskingService {

    private static final Pattern PHONE = Pattern.compile("01[016789]-?\\d{3,4}-?\\d{4}");
    private static final Pattern RESIDENT_NUMBER = Pattern.compile("\\d{6}-?[1-4]\\d{6}");
    private static final Pattern EMAIL = Pattern.compile("[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}");

    public String mask(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }
        String masked = RESIDENT_NUMBER.matcher(text).replaceAll("******-*******");
        masked = PHONE.matcher(masked).replaceAll(m -> maskPhone(m.group()));
        masked = EMAIL.matcher(masked).replaceAll("[이메일 비공개]");
        return masked;
    }

    private String maskPhone(String phone) {
        String digitsOnly = phone.replace("-", "");
        if (digitsOnly.length() < 7) {
            return "[전화번호 비공개]";
        }
        String prefix = digitsOnly.substring(0, 3);
        String suffix = digitsOnly.substring(digitsOnly.length() - 4);
        return prefix + "-****-" + suffix;
    }
}
