package com.example.board.service;

import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class EmailVerificationService {

    private final EmailService emailService;

    // 간단하게 메모리에 저장 (실무는 Redis 권장)
    private final Map<String, String> verificationCodes = new ConcurrentHashMap<>();
    private final Map<String, Long> expirationTimes = new ConcurrentHashMap<>();

    public EmailVerificationService(EmailService emailService) {
        this.emailService = emailService;
    }

    public void sendVerificationCode(String email) {
        String code = generateCode();
        verificationCodes.put(email, code);
        expirationTimes.put(email, System.currentTimeMillis() + 5 * 60 * 1000); // 5분 만료



        try {
            emailService.sendSimpleMessage(email, "인증번호 안내", "인증번호는 " + code + " 입니다.");
        } catch (Exception e) {
            // 예외 처리 (로그 등)
            System.err.println("이메일 전송 실패: " + e.getMessage());
        }
    }

    public boolean verifyCode(String email, String inputCode) {
        if (!verificationCodes.containsKey(email)) return false;

        if (System.currentTimeMillis() > expirationTimes.get(email)) {
            verificationCodes.remove(email);
            expirationTimes.remove(email);
            return false;
        }

        boolean matches = verificationCodes.get(email).equals(inputCode);
        if (matches) {
            verificationCodes.remove(email);
            expirationTimes.remove(email);
        }
        return matches;
    }

    private String generateCode() {
        Random random = new Random();
        int code = 100000 + random.nextInt(900000);
        return String.valueOf(code);
    }
}
