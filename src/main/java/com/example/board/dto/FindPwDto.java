package com.example.board.dto;

import jakarta.validation.constraints.NotBlank;

public class FindPwDto {
    @NotBlank(message ="id는 필수입니다")
    private String username;

    @NotBlank(message ="이름은 필수입니다")
    private String nickname;
}
