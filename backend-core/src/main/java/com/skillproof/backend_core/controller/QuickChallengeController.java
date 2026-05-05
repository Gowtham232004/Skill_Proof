package com.skillproof.backend_core.controller;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.skillproof.backend_core.dto.request.SubmitQuickChallengeRequest;
import com.skillproof.backend_core.exception.ApiException;
import com.skillproof.backend_core.model.QuickChallenge;
import com.skillproof.backend_core.repository.QuickChallengeRepository;
import com.skillproof.backend_core.service.AiGatewayService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api/quick-challenge")
@RequiredArgsConstructor
@Slf4j
public class QuickChallengeController {

    private final QuickChallengeRepository quickChallengeRepository;
    private final AiGatewayService aiGatewayService;

    /**
     * GET /api/quick-challenge/{token}
     * Get a quick challenge by token (for candidate to see the question)
     */
    @GetMapping("/{token}")
    public ResponseEntity<Map<String, Object>> getChallenge(@PathVariable String token) {
        log.info("Fetching quick challenge with token: {}", token);

        QuickChallenge challenge = quickChallengeRepository.findByChallengeToken(token)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "CHALLENGE_NOT_FOUND",
                        "Challenge not found or has expired"));

        Map<String, Object> response = new HashMap<>();
        response.put("id", challenge.getId());
        response.put("badgeToken", challenge.getBadgeToken());
        response.put("claimText", challenge.getClaimText());
        response.put("questionText", challenge.getQuestionText());
        response.put("sourceType", challenge.getSourceType().toString());
        response.put("challengeToken", challenge.getChallengeToken());
        response.put("createdAt", challenge.getCreatedAt().toString());

        return ResponseEntity.ok(response);
    }

    /**
     * POST /api/quick-challenge/{token}/submit
     * Submit an answer to the quick challenge
     */
    @PostMapping("/{token}/submit")
    public ResponseEntity<Map<String, Object>> submitChallenge(
            @PathVariable String token,
            @RequestBody SubmitQuickChallengeRequest request) {

        log.info("Submitting answer for quick challenge: {}", token);

        QuickChallenge challenge = quickChallengeRepository.findByChallengeToken(token)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "CHALLENGE_NOT_FOUND",
                        "Challenge not found or has expired"));

        if (challenge.getAnswerText() != null && !challenge.getAnswerText().isBlank()) {
            throw new ApiException(
                    HttpStatus.CONFLICT,
                    "CHALLENGE_ALREADY_ANSWERED",
                    "This challenge has already been answered");
        }

        String answerText = request.getAnswerText() != null ? request.getAnswerText().trim() : "";
        if (answerText.isBlank()) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "EMPTY_ANSWER",
                    "Answer cannot be empty");
        }

        // Store the answer
        challenge.setAnswerText(answerText);
        challenge.setAnsweredAt(LocalDateTime.now());

        // Evaluate the answer
        Map<String, Object> evaluationResult = aiGatewayService.evaluateSingleAnswer(
                challenge.getQuestionText(),
                null,
                null,
                answerText);

        challenge.setAccuracyScore(((Number) evaluationResult.getOrDefault("accuracy_score", 0)).intValue());
        challenge.setDepthScore(((Number) evaluationResult.getOrDefault("depth_score", 0)).intValue());
        challenge.setSpecificityScore(((Number) evaluationResult.getOrDefault("specificity_score", 0)).intValue());
        challenge.setCompositeScore(((Number) evaluationResult.getOrDefault("composite_score", 0)).doubleValue());
        challenge.setAiFeedback(String.valueOf(evaluationResult.getOrDefault("ai_feedback", "")));
        challenge.setEvaluatedAt(LocalDateTime.now());

        // Assess evidence strength
        String strengthStr = aiGatewayService.assessEvidenceStrength(challenge.getClaimText(), answerText);
        try {
            challenge.setEvidenceStrength(QuickChallenge.EvidenceStrength.valueOf(strengthStr));
        } catch (IllegalArgumentException e) {
            challenge.setEvidenceStrength(QuickChallenge.EvidenceStrength.MEDIUM);
        }

        challenge.setEvidenceJustification("Evidence assessment completed");

        quickChallengeRepository.save(challenge);
        log.info("Successfully evaluated quick challenge: {}", token);

        Map<String, Object> response = new HashMap<>();
        response.put("status", "success");
        response.put("message", "Your answer has been recorded and evaluated");
        response.put("accuracyScore", challenge.getAccuracyScore());
        response.put("depthScore", challenge.getDepthScore());
        response.put("specificityScore", challenge.getSpecificityScore());
        response.put("compositeScore", challenge.getCompositeScore());

        return ResponseEntity.ok(response);
    }
}
