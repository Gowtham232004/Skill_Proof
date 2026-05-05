# How to Test Claim Verification Locally

## Prerequisites

- Backend running on `http://localhost:8080`
- Python AI on `http://localhost:8000`
- Frontend on `http://localhost:3000`
- GROQ_API_KEY configured in backend-ai/.env

## Step 1: Start the Services

```bash
# Terminal 1: Backend
cd backend-core
./mvnw.cmd spring-boot:run

# Terminal 2: Python AI
cd backend-ai
source venv/Scripts/activate  # or venv\Scripts\activate on Windows
python -m uvicorn app.main:app --reload

# Terminal 3: Frontend
cd frontend
npm run dev
```

## Step 2: Test the Backend API

### Create a test badge token

You need an existing badge to test. If you don't have one:

```bash
# Use an existing badge token from a completed verification
# Or create one in the database for testing
```

### Test Verify Claim Endpoint

```bash
curl -X POST http://localhost:8080/api/recruiter/verify-claim \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "badgeToken": "sp_test_token_123",
    "claimText": "Built a payment gateway using Spring Boot and RabbitMQ"
  }'

# Expected response (201 Created):
# {
#   "challengeToken": "challenge_abc123",
#   "candidateUrl": "http://localhost:3000/quick-challenge/challenge_abc123",
#   "question": "When you built the payment gateway with RabbitMQ, how did you handle message failures?",
#   "message": "Challenge created successfully..."
# }
```

### Test Python AI Endpoints

```bash
# Generate claim question
curl -X POST http://localhost:8000/internal/generate-claim-question \
  -H "X-Internal-Secret: dev-internal-secret-change-me" \
  -H "Content-Type: application/json" \
  -d '{
    "claim_text": "Built a payment gateway using Spring Boot and RabbitMQ",
    "skills": "Java, Spring Boot, RabbitMQ, Microservices"
  }'

# Assess evidence strength
curl -X POST http://localhost:8000/internal/assess-evidence-strength \
  -H "X-Internal-Secret: dev-internal-secret-change-me" \
  -H "Content-Type: application/json" \
  -d '{
    "claim_text": "Built a payment gateway using Spring Boot and RabbitMQ",
    "answer_text": "We used Spring Boot for the REST API and RabbitMQ for async payment processing. We implemented a dead-letter queue for failed payments..."
  }'
```

## Step 3: Test the Frontend Flow

### 3.1 Access Recruiter Dashboard

```
1. Go to http://localhost:3000
2. Login with a recruiter account
3. Navigate to a candidate badge
4. URL: http://localhost:3000/recruiter/{badgeToken}
```

### 3.2 Create a Claim Challenge

```
1. Look for the purple "CLAIM VERIFICATION" section
2. Click "Verify Claim" button
3. Enter a test claim:
   - "Built a microservices-based order management system"
   - "Implemented OAuth2 authentication from scratch"
   - "Optimized database queries, reducing response time by 60%"
4. Click "Generate Verification Question"
5. System generates question (2-3 seconds)
6. Copy the candidate URL
```

### 3.3 Test as Candidate

```
1. Open a new tab/private window
2. Paste the candidate URL
3. You should see:
   - The claim they made
   - The generated question
   - A textarea for answer
   - 10-minute countdown timer
4. Type an answer
5. Click "Submit Answer"
6. Confirm "Answer Submitted" message
```

### 3.4 View Results

```
1. Go back to the recruiter page
2. Click "View Claim Challenges" (purple button)
3. You should see:
   - The claim
   - The generated question
   - The candidate's answer
   - Scores: Accuracy, Depth, Specificity, Composite
   - Evidence Strength badge (HIGH/MEDIUM/LOW)
   - AI feedback
```

## Step 4: Test Different Scenarios

### Scenario 1: Strong Answer (Should get HIGH evidence)

**Claim:** "Built a payment gateway using Spring Boot and RabbitMQ"

**Generated Question:** "When you built the payment gateway, how did you handle failed transactions and message processing?"

**Strong Answer:**
```
We implemented the payment processing pipeline using Spring Boot with RabbitMQ for async messaging. 
For failed transactions, we:
1. Created a dead-letter queue for failed messages
2. Implemented exponential backoff retry logic (3 attempts with 5s, 15s, 45s delays)
3. Had a compensation transaction to reverse partial payments
4. Stored transaction state in Redis for idempotency

We also handled the case where the payment succeeded but the queue message failed—using an outbox pattern 
where we ensure the message is published after the database transaction commits.
```

**Expected Result:** Evidence Strength = HIGH

---

### Scenario 2: Medium Answer (Should get MEDIUM evidence)

**Strong Answer:**
```
We used Spring Boot for the API and RabbitMQ for handling messages. We had retry logic to handle failures.
The system processes payments asynchronously using the message queue.
```

**Expected Result:** Evidence Strength = MEDIUM (less specific, generic patterns)

---

### Scenario 3: Weak Answer (Should get LOW evidence)

**Weak Answer:**
```
We built a payment system. It had a database and it worked with messaging. We made it scalable.
```

**Expected Result:** Evidence Strength = LOW (generic, no technical depth)

## Step 5: Verify Database

```sql
-- Check QuickChallenge table
SELECT * FROM quick_challenges WHERE badge_token = 'sp_test_token_123';

-- Check structure
DESC quick_challenges;
```

### Expected columns:
- id
- badge_token
- claim_text
- question_text
- source_type (CLAIM)
- challenge_token
- answer_text
- accuracy_score
- depth_score
- specificity_score
- composite_score
- ai_feedback
- evidence_strength (HIGH/MEDIUM/LOW)
- evidence_justification
- created_at
- answered_at
- evaluated_at
- badge_id

## Step 6: Test Error Scenarios

### 6.1 Invalid Badge Token

```
POST /api/recruiter/verify-claim
{
  "badgeToken": "invalid_token_xyz",
  "claimText": "Some claim"
}

Expected: 404 BADGE_NOT_FOUND
```

### 6.2 Empty Claim

```
POST /api/recruiter/verify-claim
{
  "badgeToken": "sp_test_token_123",
  "claimText": ""
}

Expected: 400 BAD_REQUEST
```

### 6.3 Answer to Already Answered Challenge

```
POST /api/quick-challenge/token/submit (twice with same token)

First: 200 OK
Second: 409 CONFLICT (CHALLENGE_ALREADY_ANSWERED)
```

### 6.4 Python AI Unavailable

```
Stop the Python backend
Try to generate a claim question

Expected: 503 AI_CLAIM_QUESTION_UNAVAILABLE
```

## Step 7: Check Logs

### Backend logs should show:

```
INFO: Recruiter 123 initiated claim verification
INFO: Verifying claim for badge token: sp_test_token_123
INFO: Successfully generated claim question
INFO: Created QuickChallenge with token: challenge_abc123
INFO: Submitting answer for quick challenge: challenge_abc123
INFO: Successfully evaluated quick challenge: challenge_abc123
```

### Python logs should show:

```
INFO: Generating claim-based question for claim: Built a payment gateway...
INFO: Successfully generated claim question
INFO: Assessing evidence strength for claim verification
INFO: Evidence strength assessed: HIGH
```

## Debugging

### Frontend not showing "Verify Claim" button?

```
1. Check browser console for errors
2. Verify you're on the recruiter badge page
3. Check if the modal CSS is loading (check DevTools)
```

### Challenge link doesn't work?

```
1. Verify token is correct
2. Check if QuickChallenge exists in database
3. Check network tab for 404 errors
```

### AI returns generic questions?

```
1. Check GROQ_API_KEY is valid
2. Check Groq rate limits/quota
3. Try with a more specific claim
```

### Timer auto-submits too early?

```
1. Check browser console for errors during submit
2. Verify API endpoint is reachable
3. Check if answer is being lost
```

## Performance Testing

### Generate 5 challenges

```bash
for i in {1..5}; do
  curl -X POST http://localhost:8080/api/recruiter/verify-claim \
    -H "Authorization: Bearer TOKEN" \
    -H "Content-Type: application/json" \
    -d "{
      \"badgeToken\": \"sp_test_$i\",
      \"claimText\": \"Claim number $i\"
    }"
  sleep 1
done
```

### Expected performance:
- Challenge generation: < 5 seconds
- Database write: < 100ms
- API response: < 1 second total

## Success Criteria ✅

- [ ] Recruiter can generate a claim challenge
- [ ] Generated question is specific (not generic)
- [ ] Candidate can access and answer the question
- [ ] Timer counts down and auto-submits
- [ ] Answer is evaluated with scores
- [ ] Evidence strength badge appears (HIGH/MEDIUM/LOW)
- [ ] All results are visible on recruiter results page
- [ ] No errors in browser console or server logs
- [ ] Database records are created correctly
- [ ] Performance is acceptable (< 5 seconds end-to-end)

## Common Test Claims

```
1. "Built a payment gateway using Spring Boot and RabbitMQ"
2. "Implemented OAuth2 authentication framework"
3. "Migrated monolith to microservices architecture"
4. "Optimized SQL queries reducing response time by 50%"
5. "Led team of 3 engineers in React refactoring"
6. "Implemented CI/CD pipeline with GitHub Actions"
7. "Built real-time chat system using WebSockets"
8. "Designed database schema for e-commerce platform"
```

## Post-Testing Cleanup

```bash
# Clear test data from database
DELETE FROM quick_challenges WHERE badge_token LIKE 'sp_test%';

# Clear browser cache
# Clear localStorage for cached reference answers
```
