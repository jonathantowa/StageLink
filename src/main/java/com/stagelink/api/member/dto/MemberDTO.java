package com.stagelink.api.member.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MemberDTO {

    private String memberId;

    @Size(max = 50)
    private String loginId;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String password;

    @NotBlank
    @Size(max = 50)
    private String memberName;

    @NotBlank
    @Size(max = 254)
    private String email;

    @NotBlank
    @Size(max = 20)
    private String phone;

    private String role;
    private String status;
    private String withdrawnAt;
    private String createdAt;
    private String updatedAt;
}