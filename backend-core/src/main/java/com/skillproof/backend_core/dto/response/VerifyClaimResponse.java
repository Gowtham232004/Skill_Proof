package com.skillproof.backend_core.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VerifyClaimResponse {

    private String challengeToken;

    private String candidateUrl;

    private String question;

    private String message;
}
