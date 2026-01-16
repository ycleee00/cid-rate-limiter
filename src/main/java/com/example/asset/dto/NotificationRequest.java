package com.example.asset.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 알림 전송 요청 DTO
 * 클라이언트로부터 알림 메시지를 받기 위한 요청 객체
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class NotificationRequest {
    @NotBlank(message = "메시지는 필수입니다.")
    private String message;
}
