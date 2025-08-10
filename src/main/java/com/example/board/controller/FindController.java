package com.example.board.controller;

import org.springframework.ui.Model;
import com.example.board.dto.FindIdDto;
import com.example.board.repository.UserRepository;
import com.example.board.service.EmailVerificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller


public class FindController {
    private final EmailVerificationService emailVerificationService;
    private final UserRepository userRepository;

    public FindController(EmailVerificationService emailVerificationService, UserRepository userRepository){
        this.emailVerificationService = emailVerificationService;
        this.userRepository = userRepository;
    }

@GetMapping("/find")
    public String Showfindpage() {
        return "find";

}
    @PostMapping("/send-code")
    public String sendCode(@RequestParam String email, Model model) {
        if (!userRepository.existsByEmail(email)) {
            model.addAttribute("message", "등록된 이메일이 아닙니다.");
            return "find";
        }

        emailVerificationService.sendVerificationCode(email);
        model.addAttribute("message", "인증번호를 이메일로 보냈습니다.");
        return "find";
    }

    @PostMapping("/verify-code")
    public String verifyCode(@RequestParam String email, @RequestParam String code, Model model) {
        boolean valid = emailVerificationService.verifyCode(email, code);
        if (valid) {
            String username = userRepository.findUsernameByEmail(email);
            model.addAttribute("username", username);
            model.addAttribute("message", "인증 성공! 아이디는 아래와 같습니다.");
        } else {
            model.addAttribute("message", "인증번호가 틀렸거나 만료되었습니다.");
        }
        return "find";
    }

}
