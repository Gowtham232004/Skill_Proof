package com.skillproof.backend_core.service;

import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.skillproof.backend_core.dto.request.VerifyClaimRequest;
import com.skillproof.backend_core.dto.response.VerifyClaimResponse;
import com.skillproof.backend_core.exception.ApiException;
import com.skillproof.backend_core.model.Badge;
import com.skillproof.backend_core.model.QuickChallenge;
import com.skillproof.backend_core.model.User;
import com.skillproof.backend_core.repository.BadgeRepository;
import com.skillproof.backend_core.repository.QuickChallengeRepository;
import com.skillproof.backend_core.repository.UserRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class RecruiterService {

    private final BadgeRepository badgeRepository;
    private final QuickChallengeRepository quickChallengeRepository;
    private final AiGatewayService aiGatewayService;
    private final UserRepository userRepository;

    @Value("${app.base-url:http://localhost:3000}")
    private String baseUrl;

    @Transactional
    public VerifyClaimResponse verifyClaim(VerifyClaimRequest request, Long recruiterId) {
        String badgeToken = request.getBadgeToken();
        String claimText = request.getClaimText();

        log.info("Verifying claim for badge token: {}", badgeToken);

        // Step 1: Validate badge token and get candidate context
        Badge badge = badgeRepository.findByVerificationToken(badgeToken)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "BADGE_NOT_FOUND",
                        "Badge with token " + badgeToken + " not found"));

        // Step 2: Extract candidate's skills from the badge
        String candidateSkills = extractSkillsFromBadge(badge);

        // Step 3: Generate claim-based question via AI
        String question = aiGatewayService.generateClaimQuestion(claimText, candidateSkills);

        // Step 4: Get recruiter user
        User recruiter = userRepository.findById(recruiterId)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "RECRUITER_NOT_FOUND",
                        "Recruiter with id " + recruiterId + " not found"));

        // Step 5: Create QuickChallenge entity
        String challengeToken = "challenge_" + UUID.randomUUID().toString().substring(0, 12);

        QuickChallenge challenge = QuickChallenge.builder()
                .badgeToken(badgeToken)
                .claimText(claimText)
                .questionText(question)
                .sourceType(QuickChallenge.SourceType.CLAIM)
                .challengeToken(challengeToken)
                .createdAt(LocalDateTime.now())
                .badge(badge)
                .recruiter(recruiter)
                .status(QuickChallenge.Status.PENDING)
                .build();

        quickChallengeRepository.save(challenge);
        log.info("Created QuickChallenge with token: {}", challengeToken);

        // Step 6: Build candidate URL and response
        String candidateUrl = baseUrl + "/quick-challenge/" + challengeToken;

        return VerifyClaimResponse.builder()
                .challengeToken(challengeToken)
                .candidateUrl(candidateUrl)
                .question(question)
                .message("Challenge created successfully. Share the candidate URL with the candidate.")
                .build();
    }

    private String extractSkillsFromBadge(Badge badge) {
        // Extract skills from the badge - this could come from the verification session
        // or from the user's profile. For now, we'll use a simple extraction.
        if (badge.getUser() != null && badge.getUser().getDisplayName() != null) {
            return badge.getUser().getDisplayName();
        }
        return "General technical skills";
    }
}
