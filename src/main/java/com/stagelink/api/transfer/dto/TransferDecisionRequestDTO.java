package com.stagelink.api.transfer.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// 지정 양도 대상 회원의 수락 또는 거절 요청을 전달한다.
//
// 21회차에서 생성한 PENDING_ACCEPTANCE 주문을 사용하며
// 새로운 양도 주문을 생성하지 않는다.
//
// 실제 지정 회원 여부와 주문 상태는 Service에서 검증한다.
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TransferDecisionRequestDTO {

    // ACCEPT: 지정 양도 수락
    // DECLINE: 지정 양도 거절
    @NotBlank
    @Pattern(regexp = "ACCEPT|DECLINE")
    private String decision;

    // 화면에서 실제로 확인한 약관 버전을 서버 기준과 대조한다.
    private Boolean agreed;
    private java.util.Set<String> agreedItems;
    private String termsVersion;
}
