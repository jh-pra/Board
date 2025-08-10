package com.example.board.controller;

import com.example.board.dto.UserRegisterDto;
import com.example.board.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.Map;

@Controller
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;
    @GetMapping("/main")
    public String mainPage() {
        return "main"; // templates/main.html 렌더링
    }



    @GetMapping("/register")//주소창 register
        public String registerForm(Model model) {
            model.addAttribute("user", new UserRegisterDto()); //model이라는 상자에 UserRegisterDto형식의 user라는 이름으로
            return "register";
        }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("user") UserRegisterDto userDto,
                           BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            return "register";
        }

        // 여기서 아이디 중복 체크를 한 번 더 할 수 있음 (보안차원)
        if (userService.isUsernameTaken(userDto.getUsername())) {
            model.addAttribute("usernameExists", true);
            return "register";
        }

        userService.register(userDto);
        return "redirect:/login";
    }

    // 아이디 중복 확인
    @ResponseBody
    @GetMapping("/check-username")
    public Map<String, Boolean> checkUsername(@RequestParam  Map<String, String> request) {
        String username = request.get("username");
        boolean exists = userService.isUsernameTaken(username);
        return Collections.singletonMap("available", !exists);
    }

    @GetMapping("/login")
    public String loginForm() {
        return "login";  // 로그인 페이지로 이동
    }
}
//html에서 <form th:action="@{/login}" method="post"> 이코드는 login으로 post방식으로 보낸다