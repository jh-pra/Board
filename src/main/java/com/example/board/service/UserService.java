package com.example.board.service;
import com.example.board.domain.User;
import com.example.board.dto.UserRegisterDto;
import com.example.board.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor

public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public boolean isUsernameTaken(String username) {
        return userRepository.existsByUsername(username); // UserRepository에서 아이디 중복 체크
    }

    public void register(UserRegisterDto dto) {
        User user = User.builder()
                .username(dto.getUsername())
                .password(passwordEncoder.encode(dto.getPassword()))
                .email(dto.getEmail())
                .nickname(dto.getNickname())
                .role("ROLE_USER")
                .build();
        userRepository.save(user);


        //새로 생성된 user객체를 DB에 저장

        //@RequiredArgsConstuructor
        // Lombok이 자동으로 아래와 같은 생성자를 생성합니다.
        // public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        //     this.userRepository = userRepository;
        //     this.passwordEncoder = passwordEncoder;
        //
    }
}
