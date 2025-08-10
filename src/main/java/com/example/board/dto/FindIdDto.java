package com.example.board.dto;

import jakarta.validation.constraints.NotBlank;

import java.util.Date;
import lombok.Data;

@Data
public class FindIdDto {
    @NotBlank(message ="이름은 필수입니다")
    private String nickname;
    private String email;
    private String verificationCode;
}
