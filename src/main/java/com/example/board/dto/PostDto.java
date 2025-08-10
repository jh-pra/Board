package com.example.board.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
@Data
public class PostDto {
    private Long id;

    @NotBlank(message = "제목을 입력하세요")
    private String title;

    @NotBlank(message = "내용을 입력하세요")
    private String content;

    private Long authorId;
}
//Post에서 정의한 엔티티중 필요한걸 골라서 dto로 사용