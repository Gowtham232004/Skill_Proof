package com.skillproof.backend_core.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import com.skillproof.backend_core.model.User;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "quick_challenges")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class QuickChallenge {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // The badge token used (e.g., "sp_abc123")
    @Column(name = "badge_token", nullable = false)
    private String badgeToken;

    // The original claim from recruiter
    @Column(name = "claim_text", columnDefinition = "TEXT", nullable = false)
    private String claimText;

    // AI-generated question based on the claim
    @Column(name = "question_text", columnDefinition = "TEXT", nullable = false)
    private String questionText;

    // Type of source: CLAIM, CODE_SNIPPET, etc.
    @Enumerated(EnumType.STRING)
    @Column(name = "source_type", nullable = false)
    @Builder.Default
    private SourceType sourceType = SourceType.CLAIM;

    // Status of the challenge
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    @Builder.Default
    private Status status = Status.PENDING;

    // Random token for candidate URL (e.g., "challenge_xyz789")
    @Column(name = "challenge_token", unique = true, nullable = false)
    private String challengeToken;

    // The candidate's answer to the question
    @Column(name = "answer_text", columnDefinition = "TEXT")
    private String answerText;

    // AI evaluation scores (0-10 scale)
    @Column(name = "accuracy_score")
    private Integer accuracyScore;

    @Column(name = "depth_score")
    private Integer depthScore;

    @Column(name = "specificity_score")
    private Integer specificityScore;

    // Composite score
    @Column(name = "composite_score")
    private Double compositeScore;

    // AI feedback on the answer
    @Column(name = "ai_feedback", columnDefinition = "TEXT")
    private String aiFeedback;

    // Evidence strength assessment (HIGH, MEDIUM, LOW)
    @Enumerated(EnumType.STRING)
    @Column(name = "evidence_strength")
    private EvidenceStrength evidenceStrength;

    // AI justification for evidence strength
    @Column(name = "evidence_justification", columnDefinition = "TEXT")
    private String evidenceJustification;

    // Timestamps
    @Column(name = "created_at", nullable = false)
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "answered_at")
    private LocalDateTime answeredAt;

    @Column(name = "evaluated_at")
    private LocalDateTime evaluatedAt;

    @Column(name = "expires_at")
    @Builder.Default
    private LocalDateTime expiresAt = LocalDateTime.now().plusHours(24);

    // Reference to the badge for querying purposes
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "badge_id")
    private Badge badge;

    // Reference to the recruiter who created this challenge
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recruiter_id", nullable = false)
    private User recruiter;

    public enum SourceType {
        CLAIM,
        CODE_SNIPPET
    }

    public enum EvidenceStrength {
        HIGH,
        MEDIUM,
        LOW
    }

    public enum Status {
        PENDING,
        ANSWERED,
        EVALUATED
    }
}
