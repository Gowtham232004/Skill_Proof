# Claim Verification Feature - Demo Script & Documentation

## 2-Minute Demo Script

**[0:00-0:15] PROBLEM SETUP**
"Recruiters face one critical problem: they can't trust resumes. Any candidate can claim they built a payment gateway or led a team—but did they *actually* do it?

Our current platform verifies code through GitHub analysis. But not every skill gets committed to a public repo. That's where **Claim Verification** comes in."

**[0:15-0:30] THE SOLUTION**
"Instead of asking 'Are you a good developer?', we ask: 'You claim you built X—can you explain Y about it?'

For example, if a candidate says 'Built a payment gateway using Spring Boot and RabbitMQ', we generate a specific question: 'What challenges did you face with async processing? How would you handle a failed RabbitMQ message?'

This isn't generic. It's *their* claim. And only someone who actually did that work will answer it well."

**[0:30-0:45] RECRUITER EXPERIENCE**
Demo walk-through:
1. Open a candidate's badge (from portfolio verification)
2. Click "Verify Claim"
3. Paste a resume bullet: "Led microservices migration from monolith"
4. System generates a specific question instantly
5. Share the challenge link with the candidate

**[0:45-1:00] CANDIDATE EXPERIENCE**
Demo walk-through:
1. Candidate receives the link
2. Reads the claim they made
3. Reads the generated question
4. Types their answer (10-minute timer)
5. System evaluates accuracy, depth, specificity

**[1:00-1:15] THE RESULTS**
Show the result page:
1. Original claim + generated question + their answer side-by-side
2. AI scores: accuracy, depth, specificity
3. **Evidence Strength Badge**: HIGH, MEDIUM, or LOW
   - HIGH = Strong evidence they actually did this
   - MEDIUM = Some evidence with gaps
   - LOW = Generic answer that doesn't prove the claim

**[1:15-2:00] CLOSING NARRATIVE**
"This solves the #1 recruiter pain point in 3 ways:

1. **It's Specific**: Every question is custom-crafted from *their* claim, not a generic template.

2. **It's Fast**: 2 minutes to generate a challenge, 10 minutes to get a result. No scheduling, no long interviews.

3. **It's Verifiable**: The recruiter sees the full answer, the AI scores, and an evidence strength badge. They make the final call.

And because it reuses our existing Quick Challenge infrastructure, we didn't break anything. The pillars of portfolio verification, Docker deployment, and PR review are still working. Claim Verification is built *on top* of what already works.

This is what turns 'I built this' into *proof that I built this.*"

---

## Feature Walkthrough

### Recruiter Flow

#### Step 1: Open Candidate Badge
```
1. Go to Recruiter Dashboard (/recruiter)
2. Click a candidate's name
3. View their verification scores and evidence
```

#### Step 2: Click "Verify Claim"
```
The button is in the purple section marked "CLAIM VERIFICATION"
It opens a modal with a textarea for entering the claim
```

#### Step 3: Enter a Resume Claim
```
Example claims to test:
- "Built a payment gateway using Spring Boot and RabbitMQ"
- "Implemented OAuth2 authentication from scratch"
- "Optimized database queries, improved response time by 50%"
- "Led a team of 3 junior developers in a React migration"
```

#### Step 4: Generate Challenge
```
Click "Generate Verification Question"
System calls: POST /api/recruiter/verify-claim
Backend:
  - Validates badge token
  - Extracts candidate skills
  - Calls Python AI: /internal/generate-claim-question
  - Creates QuickChallenge entity
  - Returns candidateUrl
Frontend shows the generated challenge link
```

#### Step 5: Share with Candidate
```
Copy the link and send to candidate
Link format: http://localhost:3000/quick-challenge/{token}
```

### Candidate Flow

#### Step 1: Open Challenge Link
```
Candidate clicks the link from the recruiter
Page loads the claim and generated question
10-minute countdown starts
```

#### Step 2: Read Question
```
Candidate sees:
- The claim they made (in purple)
- The generated question (in blue)
- A textarea to answer
```

#### Step 3: Answer Question
```
Candidate types their answer
No time pressure—they can answer whenever, but timer runs out at 10 minutes
If time expires, answer auto-submits
```

#### Step 4: Submit
```
Click "Submit Answer"
System calls: POST /api/quick-challenge/{token}/submit
Backend:
  - Stores answer
  - Calls AI evaluator: evaluateSingleAnswer()
  - Calculates scores: accuracy, depth, specificity
  - Calls evidence strength assessor
  - Stores results
Frontend shows "Answer Submitted" success message
```

### Recruiter Results Page

#### Step 1: Navigate to Results
```
From the candidate badge page, click "View Claim Challenges"
Or go directly to: /recruiter/{badgeToken}/claim-challenges
```

#### Step 2: Review Each Challenge
```
For each claim challenge, show:
1. The original claim
2. The generated question
3. The candidate's answer
4. Scores: Accuracy, Depth, Specificity, Composite (out of 10)
5. AI feedback/rationale
6. Evidence Strength Badge (HIGH/MEDIUM/LOW)
```

#### Step 3: Make a Decision
```
Based on the evidence strength and scores:
- HIGH strength + high scores = Confidence in the claim
- MEDIUM strength = Some questions, might need live follow-up
- LOW strength = Likely didn't do this, or can't articulate it
```

---

## API Endpoints

### Recruiter Endpoints

**POST /api/recruiter/verify-claim**
```
Request:
{
  "badgeToken": "sp_abc123",
  "claimText": "Built a payment gateway using Spring Boot and RabbitMQ"
}

Response (201 Created):
{
  "challengeToken": "challenge_xyz789",
  "candidateUrl": "http://localhost:3000/quick-challenge/challenge_xyz789",
  "question": "What challenges did you face...",
  "message": "Challenge created successfully..."
}
```

**GET /api/recruiter/candidates/{badgeToken}/claim-challenges**
```
Response (200 OK):
[
  {
    "id": 1,
    "challengeToken": "challenge_xyz789",
    "claimText": "...",
    "questionText": "...",
    "answerText": "...",
    "accuracyScore": 8,
    "depthScore": 7,
    "specificityScore": 9,
    "compositeScore": 8.0,
    "aiFeedback": "...",
    "evidenceStrength": "HIGH",
    "evidenceJustification": "Strong evidence of hands-on experience",
    "answered": true,
    "answeredAt": "2026-05-05T14:30:00"
  }
]
```

### Candidate Endpoints

**GET /api/quick-challenge/{token}**
```
Response (200 OK):
{
  "id": 1,
  "badgeToken": "sp_abc123",
  "claimText": "...",
  "questionText": "...",
  "sourceType": "CLAIM",
  "challengeToken": "challenge_xyz789",
  "createdAt": "2026-05-05T14:00:00"
}
```

**POST /api/quick-challenge/{token}/submit**
```
Request:
{
  "answerText": "We used Spring Boot with async processing via RabbitMQ..."
}

Response (200 OK):
{
  "status": "success",
  "message": "Your answer has been recorded and evaluated",
  "accuracyScore": 8,
  "depthScore": 7,
  "specificityScore": 9,
  "compositeScore": 8.0
}
```

### Python AI Endpoints

**POST /internal/generate-claim-question**
```
Request:
{
  "claim_text": "Built a payment gateway using Spring Boot and RabbitMQ",
  "skills": "Java, Spring Boot, RabbitMQ, Microservices"
}

Response:
{
  "question": "When designing your payment gateway with RabbitMQ, how did you handle scenarios where a message failed to process? Did you implement a dead-letter queue, and if so, what was your retry strategy?",
  "status": "success"
}
```

**POST /internal/assess-evidence-strength**
```
Request:
{
  "claim_text": "Built a payment gateway using Spring Boot and RabbitMQ",
  "answer_text": "We used Spring Boot for the API and RabbitMQ for async payment processing..."
}

Response:
{
  "strength": "HIGH",
  "justification": "Candidate demonstrates deep understanding of both Spring Boot and RabbitMQ with specific architectural decisions.",
  "status": "success"
}
```

---

## Testing Checklist

### Manual Testing

**Backend**
- [ ] POST /api/recruiter/verify-claim with valid badge token
- [ ] POST /api/recruiter/verify-claim with invalid badge token (should return 404)
- [ ] Verify QuickChallenge entity is created with correct fields
- [ ] GET /api/quick-challenge/{token} returns the challenge
- [ ] POST /api/quick-challenge/{token}/submit evaluates the answer
- [ ] Evidence strength assessment returns HIGH/MEDIUM/LOW
- [ ] GET /api/recruiter/candidates/{badgeToken}/claim-challenges lists all challenges

**Python AI**
- [ ] /internal/generate-claim-question with varied claims
- [ ] /internal/assess-evidence-strength with strong answers
- [ ] /internal/assess-evidence-strength with weak answers
- [ ] Error handling when Groq API unavailable

**Frontend**
- [ ] "Verify Claim" button appears on recruiter badge page
- [ ] Modal opens and closes correctly
- [ ] Claim text can be entered and submitted
- [ ] Challenge link is displayed
- [ ] Link can be copied
- [ ] Quick challenge page loads with correct question
- [ ] 10-minute timer counts down
- [ ] Answer can be submitted
- [ ] Results page shows all challenges
- [ ] Evidence strength badge displays correctly

### Test Claims

Use these for testing:
1. "Built a payment gateway using Spring Boot and RabbitMQ"
2. "Implemented OAuth2 authentication from scratch"
3. "Optimized database queries, improved response time by 50%"
4. "Led a team of 3 junior developers"
5. "Migrated from monolith to microservices architecture"

### Test Answers

For each claim, test:
1. **Strong answer** (should get HIGH evidence)
   - Specific technical details
   - Mentions challenges and solutions
   - Shows deep understanding

2. **Medium answer** (should get MEDIUM evidence)
   - Generic but relevant
   - Some technical terms
   - Lacks specific details

3. **Weak answer** (should get LOW evidence)
   - Generic or off-topic
   - No specifics
   - Could apply to many similar claims

---

## Troubleshooting

### Common Issues

**Issue: "AI service unavailable"**
- Check if Python backend (port 8000) is running
- Verify GROQ_API_KEY is set in backend-ai/.env
- Check network connectivity between Spring Boot and Python backend

**Issue: "Challenge not found"**
- Verify challenge token is spelled correctly
- Check if challenge has expired
- Ensure the badge token is valid

**Issue: "Badge not found"**
- Verify recruiter is using the correct badge token
- Check if badge has been deleted or is inactive

**Issue: Evaluator returns generic feedback**
- Python AI may be rate-limited or quota-exhausted
- Try submitting again
- Check Groq API account status

---

## Architecture Notes

### Entity Relationships
```
Badge
  ↓
QuickChallenge (stores claim verification)
  - badgeToken (reference to Badge)
  - questionText (AI-generated)
  - answerText (candidate's response)
  - scores (accuracy, depth, specificity, composite)
  - evidenceStrength (HIGH/MEDIUM/LOW)
```

### Data Flow
```
Recruiter enters claim
  ↓
RecruiterService.verifyClaim()
  ↓
AiGatewayService.generateClaimQuestion()
  ↓
Python: /internal/generate-claim-question (Groq)
  ↓
QuickChallenge created with token
  ↓
Candidate link generated and returned
  ↓
Candidate opens link and answers
  ↓
QuickChallengeController.submitChallenge()
  ↓
AiGatewayService.evaluateSingleAnswer() + assessEvidenceStrength()
  ↓
Results stored in QuickChallenge
  ↓
Recruiter views results page
```

### Why This Matters

**Without Claim Verification:**
- Recruiter sees "Built a payment gateway"
- Has no way to verify without code on GitHub
- Relies on gut feeling or asking generic questions

**With Claim Verification:**
- Recruiter generates a specific question from the claim
- Candidate must demonstrate knowledge
- AI evaluates depth and accuracy
- Evidence strength badge shows confidence level
- All in 12 minutes (2 to generate, 10 to answer)

---

## Next Steps (Post-MVP)

1. **Async Queues**: Use message queue for long-running AI evaluations
2. **Evidence History**: Track all claims over time for pattern analysis
3. **Skill Tags**: Extract skills from claims and correlate with results
4. **Recruiter Analytics**: Dashboard showing claim verification success rates
5. **Candidate Prep**: Show candidates what kinds of questions they might get
6. **Integration with Live Interview**: Auto-suggest follow-up questions based on weak evidence
