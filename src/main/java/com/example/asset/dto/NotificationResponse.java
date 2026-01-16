package com.example.asset.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 알림 전송 응답 DTO
 * 알림 전송 결과를 클라이언트에게 반환하기 위한 응답 객체
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class NotificationResponse {
    private String status;
    private String message;

    /**
     * 성공 응답을 생성
     *
     * @param message 성공 메시지
     * @return 성공 응답 객체
     */
    public static NotificationResponse success(String message) {
        return new NotificationResponse("SUCCESS", message);
    }

    /**
     * 오류 응답을 생성
     *
     * @param code 오류 코드
     * @param message 오류 메시지
     * @return 오류 응답 객체
     */
    public static NotificationResponse error(String code, String message) {
        return new NotificationResponse(code, message);
    }
}
