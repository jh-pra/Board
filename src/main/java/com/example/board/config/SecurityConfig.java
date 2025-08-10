// src/main/java/com/example/board/config/SecurityConfig.java

package com.example.board.config;

import com.example.board.repository.UserRepository;
import com.example.board.service.CustomUserDetailsService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final CustomUserDetailsService customUserDetailsService;
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                //.csrf(csrf -> csrf.disable()) // remove or comment this line
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/find",                // GET 요청
                                "/send-code",          // POST 요청
                                "/verify-code",        // POST 요청
                                "/find-id/**","/register", "/login", "/css/**", "/h2-console/**", "/main", "/check-username").permitAll()
                        .anyRequest().authenticated()
                

                ).formLogin(form ->
                        form.loginPage("/login")
                                .defaultSuccessUrl("/main", true)
                )
                .logout(logout -> logout.logoutSuccessUrl("/login"))
                .headers(headers -> headers.frameOptions(frameOptions -> frameOptions.sameOrigin()));

        return http.build();
    }




    @Bean
    public PasswordEncoder passwordEncoder() {

        return new BCryptPasswordEncoder();
    }

}