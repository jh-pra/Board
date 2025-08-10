package com.example.board.domain;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder

public class Post {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    //@GeneratedValue(strategy = GenerationType.IDENTITY): 자동 증가(AUTO_INCREMENT) 전략 사용.
    //DB가 알아서 ID 값을 생성합니다 (MySQL 등에서 흔히 사용).
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String content;

    @ManyToOne(fetch = FetchType.LAZY)
    //@ManyToOne: 다대일 관계 (여러 개의 게시글이 하나의 사용자에 연결됨).
    @JoinColumn(name = "user_id")
    private User author;  // 작성자

    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();
    //생성시간

    private LocalDateTime updatedAt;
    //수정시간

    private int viewCount = 0;
}
