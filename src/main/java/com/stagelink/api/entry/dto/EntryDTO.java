package com.stagelink.api.entry.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.Instant;

// 현장 입장 처리 결과를 전달한다.
// 입장 QR 원문은 응답이나 로그에 포함하지 않는다.
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EntryDTO {

    private String ticketId;
    private String result;
    private Instant usedAt;

    // 현장에서 선택한 공연 회차와 스캔한 QR을 함께 전달한다.
    // 입장 담당자는 서버의 로그인 정보로 확인한다.
    @Getter
    @Setter
    @NoArgsConstructor
    public static class Request {

        @NotBlank(message = "공연 회차를 선택해 주세요.")
        @Pattern(regexp = "[1-9][0-9]{0,17}", message = "공연 회차 ID가 올바르지 않습니다.")
        private String sessionId;

        @NotBlank(message = "입장 QR을 확인해 주세요.")
        private String token;
    }
}
