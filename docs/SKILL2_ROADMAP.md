# SkillProof /skill2 – 2-Week Implementation Roadmap

**Current Date:** April 25, 2026  
**Target Demo Date:** May 9, 2026 (2 weeks)  
**Status:** Planning complete; ready to implement  
**Folder:** `/skill2` (working copy; `/skill` frozen for production demo)

---

## EXECUTIVE SUMMARY

Your invigilator raised three core concerns:

1. **Circular Evaluation:** "AI generates → AI evaluates. How is that trustworthy?"
2. **Random Questions:** "5 questions don't prove job readiness."
3. **No Unique Workflow:** "Why not just use LeetCode + Zoom + LinkedIn?"

**Our /skill2 Solution:**

| Concern | /skill (Current) | /skill2 (New) | Result |
|---------|-----------------|---------------|--------|
| Trust | Pure LLM scoring | Expected answers locked at generation | ✅ Deterministic, auditable |
| Job-Relevance | Isolated questions | Scenario unifies all challenges | ✅ Context-driven |
| Uniqueness | Separate features | Live Proof Mode: video + code + score | ✅ Integrated, differentiated |

---

## WHAT'S ALREADY WORKING (DON'T TOUCH)

```
/skill/
├─ backend-core       (Spring Boot – running on 8080)
├─ backend-ai         (FastAPI + Groq – running on 8000)
├─ frontend           (React Next.js – running on 3000)
└─ [Features]
    ├─ GitHub OAuth & repo fetch
    ├─ AI question generation (5 questions)
    ├─ Candidate answer submission
    ├─ AI evaluation with rubric
    ├─ Badge generation + verification
    ├─ Recruiter dashboard
    ├─ Live sessions (video)
    ├─ Quick challenges
    ├─ PR code review challenges
    └─ Manual + repo-grounded coding challenges
```

**Status:** Demo-ready. Works end-to-end.

---

## WHAT'S NEW IN /skill2 (Next 2 Weeks)

### 6 Features to Implement (Priority Order)

| # | Feature | Days | Why First? | Copilot Prompt |
|---|---------|------|-----------|-----------------|
| 1 | **Role-Based Landing** | 1 | Foundation; all routes depend on role | Prompt 1 |
| 2 | **Scenario Creation** | 2 | Unifying layer for all challenges | Prompt 2 |
| 3 | **PIIE Analysis** | 2 | Resume verification; high visual impact | Prompt 3 |
| 4 | **Mock Interview Prep** | 2 | Candidate practice; reuses existing pipeline | Prompt 4 |
| 5 | **Live Proof Mode** | 3 | Killer feature; video + code + score | Prompt 5 |
| 6 | **Speech-to-Text** | 0.5 | Browser API; add at end | Prompt 6 |
| | **Testing + Polish** | 1.5 | Bug fixes, UX tweaks, integration testing | N/A |
| | **TOTAL** | **~12 days** | **Fits in 2 weeks + 2-day buffer** | — |

---

## WEEK-BY-WEEK BREAKDOWN

### WEEK 1: Core Foundations (Days 1-7)

**Day 1 – Monday, April 28**
- [ ] Copy /skill to /skill2
- [ ] Test that /skill2 starts correctly
- [ ] Implement **Prompt 1** (Role-Based Landing Page)
  - Result: LandingPage.jsx renders two cards (Recruiter/Candidate)
  - Test: http://localhost:3000 shows cards
- [ ] Push to Git

**Days 2-3 – Tuesday-Wednesday, April 29-30**
- [ ] Implement **Prompt 2** (Scenario Creation)
  - Result: 5-step wizard for creating job scenarios
  - Result: Scenario stored in database
  - Test: Create a scenario, verify data in DB
- [ ] Push to Git

**Days 4-5 – Thursday-Friday, May 1-2**
- [ ] Implement **Prompt 3** (PIIE Analysis)
  - Result: POST /api/piie/analyze endpoint returns score breakdown
  - Result: PIIEReport.jsx displays score with drill-down
  - Test: curl POST, verify GitHub API calls working
- [ ] Push to Git

**Day 6-7 – Saturday-Sunday, May 3-4**
- [ ] Implement **Prompt 4** (Mock Interview Prep)
  - Result: Candidate connects GitHub repo, answers generated questions
  - Result: MockPrepReport.jsx shows scores and feedback
  - Test: Start mock session, submit answers, view report
- [ ] Integration test: All 4 features working together
- [ ] Push to Git

### WEEK 2: Polish + Killer Feature (Days 8-14)

**Days 8-10 – Monday-Wednesday, May 5-7**
- [ ] Implement **Prompt 5** (Live Proof Mode)
  - Result: WebSocket endpoint for code sync
  - Result: Monaco editor in React with live sync
  - Result: Test results update in real-time
  - Test: Candidate types code → recruiter sees live update
- [ ] Debug WebSocket CORS issues
- [ ] Test Jitsi iframe embedding
- [ ] Push to Git

**Day 11 – Thursday, May 8**
- [ ] Implement **Prompt 6** (Speech-to-Text)
  - Result: Speech recognition in live session
  - Result: Concepts matched displayed
  - Test: Browser speech API works
- [ ] Full end-to-end integration test (all 6 features)
- [ ] Push to Git

**Day 12 – Friday, May 9 (Demo Day)**
- [ ] Final polish + bug fixes
- [ ] Record demo video (backup if live demo fails)
- [ ] Prepare presentation slides
- [ ] **LIVE DEMO or VIDEO DEMO**

---

## IMPLEMENTATION CHECKLIST

### Before Day 1 Starts

- [ ] Copy /skill to /skill2: `cp -r /skill /skill2`
- [ ] Start all services:
  ```bash
  # Terminal 1
  cd /skill2/backend-core && mvn spring-boot:run
  
  # Terminal 2
  cd /skill2/backend-ai && python -m uvicorn app.main:app --port 8000 --reload
  
  # Terminal 3
  cd /skill2/frontend && npm run dev
  ```
- [ ] Verify all three running (8080, 8000, 3000)
- [ ] Test existing features still work
- [ ] Create Git commit: "Initial /skill2 copy"

### Day 1 – Landing Page (Copilot Prompt 1)

**Inputs to Copilot:**
- Copy entire Prompt 1 from `SKILL2_COPILOT_PROMPTS.md`
- Emphasize: "Do NOT modify /skill. Changes only in /skill2."

**Expected Output:**
```
Frontend:
  - LandingPage.jsx at /skill2/frontend/src/app/page.tsx
  - Two card buttons
  - Routes to /recruiter/login and /candidate/login

Backend:
  - JWT includes role: ROLE_RECRUITER or ROLE_CANDIDATE
  - /api/auth/register accepts role parameter
  - User model has role field
```

**Validation:**
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testrecruiter",
    "password": "pass123",
    "email": "recruiter@test.com",
    "role": "ROLE_RECRUITER"
  }'

# Should return JWT with role field
```

**Git Commit:**
```bash
git add .
git commit -m "Feature: Role-based landing page (Prompt 1)"
git push origin main
```

### Day 2-3 – Scenario Creation (Copilot Prompt 2)

**Inputs to Copilot:**
- Copy Prompt 2 from `SKILL2_COPILOT_PROMPTS.md`

**Expected Output:**
```
Backend:
  - Scenario entity with all fields
  - ScenarioRepository and ScenarioService
  - POST /api/recruiter/scenario/create endpoint

Frontend:
  - CreateScenario.jsx 5-step wizard
  - Step 2: 4 mode cards (PUBLIC_REPO, SNIPPET, JOB_ONLY, SYNTHETIC)
  - Validation and submission
```

**Validation:**
```bash
curl -X POST http://localhost:8080/api/recruiter/scenario/create \
  -H "Authorization: Bearer {recruiter_jwt}" \
  -d '{
    "job_title": "Senior Backend Engineer",
    "required_skills": ["Java", "Spring Boot"],
    "experience_level": "SENIOR",
    "data_source_mode": "PUBLIC_REPO",
    "data_source_value": "https://github.com/user/repo"
  }'

# Check response has scenario_id
# Check database: SELECT * FROM scenarios;
```

**Git Commit:**
```bash
git commit -m "Feature: Scenario creation page (Prompt 2)"
```

### Day 4-5 – PIIE Analysis (Copilot Prompt 3)

**Inputs to Copilot:**
- Copy Prompt 3 from `SKILL2_COPILOT_PROMPTS.md`
- Set env var: `GITHUB_TOKEN={your_github_token}` (for 5000 req/hr)

**Expected Output:**
```
Backend:
  - POST /api/piie/analyze endpoint
  - 7 checks: GitHub account, skills match, project exists, not fork, language match, commit activity, PR participation
  - Returns breakdown with scores, flags, recommendation

Frontend:
  - PIIEReport.jsx displays score and breakdown
  - Color coding: green/amber/red
  - Flags displayed as badges
```

**Validation:**
```bash
curl -X POST http://localhost:8000/api/piie/analyze \
  -H "Content-Type: application/json" \
  -d '{
    "github_username": "octocat",
    "resume_text": "Java, Spring Boot, 5 years experience"
  }'

# Check response has total_score, breakdown array, flags
```

**Git Commit:**
```bash
git commit -m "Feature: PIIE analysis engine (Prompt 3)"
```

### Day 6-7 – Mock Interview Prep (Copilot Prompt 4)

**Inputs to Copilot:**
- Copy Prompt 4 from `SKILL2_COPILOT_PROMPTS.md`

**Expected Output:**
```
Backend:
  - POST /api/mock/start endpoint
  - POST /api/mock/submit-answer endpoint
  - GET /api/mock/{sessionId}/report endpoint

Frontend:
  - MockPrepSession.jsx 3-step flow
  - Question display + answer textarea
  - Score display + feedback
  - Report with summary
```

**Validation:**
```bash
curl -X POST http://localhost:8000/api/mock/start \
  -d '{ "github_repo_url": "https://github.com/user/repo", "mode": "QUICK" }'

# Should return session_id and 5 questions
```

**Git Commit:**
```bash
git commit -m "Feature: Mock interview prep (Prompt 4)"
```

### Days 8-10 – Live Proof Mode (Copilot Prompt 5)

**Inputs to Copilot:**
- Copy Prompt 5 from `SKILL2_COPILOT_PROMPTS.md`
- Install Monaco: `npm install @monaco-editor/react` in /skill2/frontend

**Expected Output:**
```
Backend:
  - WebSocket endpoint: ws://localhost:8000/ws/live/{room_id}
  - Code sync events
  - Test result events

Frontend:
  - LiveProofRoom.jsx split layout
  - Left: Jitsi iframe + question + transcript
  - Right: Monaco editor + Run button + score bar
  - WebSocket code_update listener
```

**Validation:**
```
1. Open http://localhost:3000/live/testroom?role=recruiter
2. Open http://localhost:3000/live/testroom?role=candidate
3. Candidate types in Monaco editor
4. Recruiter's Monaco updates live (WebSocket sync)
```

**Common Issues:**
- ❌ Jitsi iframe shows blank: Add `allow="camera; microphone"`
- ❌ WebSocket doesn't connect: Check CORS in FastAPI, browser console
- ❌ Code sync is slow: Batch updates, reduce frequency

**Git Commit:**
```bash
git commit -m "Feature: Live Proof Mode with WebSocket (Prompt 5)"
```

### Day 11 – Speech-to-Text (Copilot Prompt 6)

**Inputs to Copilot:**
- Copy Prompt 6 from `SKILL2_COPILOT_PROMPTS.md`

**Expected Output:**
```
Frontend:
  - Speech recognition button in LiveProofRoom.jsx
  - Transcript display (live updating)
  - Concept matching (green chips for matched, grey for unmatched)
```

**Validation:**
```
1. Open live session
2. Click "Start Explaining"
3. Speak into microphone: "I use @Transactional for atomicity"
4. Transcript should appear
5. Concepts should be highlighted
```

**Git Commit:**
```bash
git commit -m "Feature: Speech-to-text in Live Proof Mode (Prompt 6)"
```

---

## TESTING STRATEGY

### Unit Testing (Per Component)

```bash
# After each prompt, run these tests
npm test -- LandingPage.test.jsx
npm test -- CreateScenario.test.jsx
npm test -- PIIEReport.test.jsx
npm test -- MockPrepSession.test.jsx
npm test -- LiveProofRoom.test.jsx
```

### Integration Testing (Full Flow)

**Recruiter Flow:**
1. Login with recruiter role → /recruiter/dashboard ✅
2. Create scenario → verify in DB ✅
3. View PIIE scores for applicants ✅
4. Start live session → verify WebSocket connects ✅
5. Monitor candidate coding in real-time ✅

**Candidate Flow:**
1. Login with candidate role → /candidate/home ✅
2. Start mock prep → select GitHub repo ✅
3. Answer questions → see scores ✅
4. Join live session → code + video + speech ✅
5. View final results ✅

### Regression Testing (Ensure /skill Still Works)

- [ ] GitHub OAuth flow still works
- [ ] Badge generation still works
- [ ] Challenge submission still works
- [ ] No errors in browser console
- [ ] No errors in backend logs

---

## DEMO SCRIPT (5-7 Minutes)

### Setup (Before Demo)

1. Have /skill running in background (as backup)
2. Have /skill2 fully running (backend-core, backend-ai, frontend)
3. Pre-create 1-2 test Scenarios (to save time)
4. Pre-generate 1 PIIE report (to show data)
5. Have two browser windows open (recruiter + candidate)

### Demo Flow

**Slide 1 – Problem (30 sec)**
> "Current hiring flows are broken. Recruiters can't verify resume claims, questions are random, and evaluation is subjective. Your invigilator asked: How do you validate that? Today we show /skill2."

**Slide 2 – Landing Page (30 sec)**
> "First, we split the experience. Recruiter or Candidate?"
- Show LandingPage with two cards
- Click Recruiter → login flow

**Slide 3 – Scenario Creation (60 sec)**
> "Recruiter creates a job scenario. Not random questions—job-specific context."
- Click "New Scenario"
- Fill job title: "Senior Spring Boot Developer"
- Fill skills: [Java, Spring Boot, PostgreSQL]
- Choose mode: PUBLIC_REPO
- Enter repo: https://github.com/user/repo
- Show preview of generated context + sample questions
- Click Publish
- Show: "Scenario created! 5 questions + 1 coding challenge + 1 PR review + 2 live tasks"

**Slide 4 – PIIE (60 sec)**
> "A candidate applies. PIIE instantly verifies their resume."
- Navigate to Recruiter Dashboard
- Show candidate list with PIIE scores
- Click on one candidate → show detailed PIIE report
- Show: Score 78/100, breakdown of 7 checks, flags
- Explain: "This saved us reviewing GitHub manually. Score is transparent."

**Slide 5 – Mock Prep (60 sec)**
> "Candidate practices first using their own code."
- Switch to Candidate view
- Click "Start Mock Interview"
- Connect GitHub, select repo
- Show: 5 questions generated from their code
- Answer one question, show score + matched keywords
- Show: "Ready for Interview: YES"

**Slide 6 – Live Proof Mode (120 sec)** ← THE KILLER FEATURE
> "Live interview. Video + code + score in ONE screen. No switching between Zoom and LeetCode."
- Open two browser windows: http://localhost:3000/live/testroom?role=recruiter and ?role=candidate
- In candidate window: type code (Java class)
- In recruiter window: show code updating live
- Candidate clicks Run → test results appear for both
- Show score bar updating: "3/4 PASS (75%)"
- Candidate speaks: "I use @Transactional for atomicity"
- Recruiter window shows: Transcript + matched concepts

**Slide 7 – Summary (60 sec)**
> "This is not LeetCode + Zoom + LinkedIn. One platform. Everything integrated."

Show table:
| | LeetCode | Zoom | LinkedIn | SkillProof |
|---|----------|------|----------|-----------|
| Resume verification | ❌ | ❌ | ❌ | ✅ PIIE |
| Job-grounded questions | ❌ | ❌ | ❌ | ✅ Scenario |
| Video + Code in one screen | ❌ | ❌ | ❌ | ✅ Live Proof |
| Deterministic scoring | ✅ | ❌ | ❌ | ✅ Test cases + ground truth |
| Candidate mock prep | ❌ | ❌ | ❌ | ✅ Own GitHub |

**Final Line:**
> "We don't test candidates. We verify them. Resume → Authenticity → Job-Skill → Live Proof. Every layer checks out."

---

## RISK MITIGATION

### Risk 1: WebSocket CORS Fails

**Mitigation:**
- Test WebSocket separately (simple echo endpoint first)
- Have backup: if WebSocket fails in demo, show static code sync (HTML prerendered)
- Jitsi iframe: already embedded, lower risk

### Risk 2: GitHub API Rate Limit

**Mitigation:**
- Pre-cache PIIE results for demo candidates
- Use GITHUB_TOKEN env var (5000 req/hr)
- Have fallback message: "Analysis in progress, check back soon"

### Risk 3: Groq API Down

**Mitigation:**
- Pre-generate questions for demo scenarios
- Have mock questions stored if generation fails
- Fall back to deterministic rule-based questions

### Risk 4: Browser Compatibility (Speech API)

**Mitigation:**
- Test on Chrome, Edge, Safari (has webkitSpeechRecognition)
- Show fallback message on Firefox
- For demo, use Chrome (safest)

### Risk 5: Integration Breaks Existing /skill Features

**Mitigation:**
- /skill is frozen (Git branch protection)
- /skill2 is experimental copy
- Test all existing flows before demo
- If /skill2 breaks, demo from /skill (existing features work 100%)

---

## GIT WORKFLOW

### Repo Structure

```
.
├─ skill/           (frozen; production demo)
├─ skill2/          (experimental; new features)
└─ docs/
    ├─ SKILL2_STRATEGIC_ANALYSIS.md
    ├─ SKILL2_COPILOT_PROMPTS.md
    ├─ INVIGILATOR_QA_DEFENSE.md
    └─ SKILL2_ROADMAP.md (this file)
```

### Branching Strategy

```bash
# Day 1: Create feature branch
git checkout -b feature/skill2-full

# After each prompt, create a feature branch
git checkout -b feature/skill2-{feature-name}
# ... implement feature ...
git commit -m "Feature: {feature} ({Prompt N})"
git push origin feature/skill2-{feature-name}

# At end of day, merge to develop
git checkout develop
git merge feature/skill2-{feature-name}
git push origin develop

# Day 14: Merge to main (release)
git checkout main
git merge develop
git push origin main
```

### Commit Message Format

```
Feature: {Feature Name} ({Prompt Number})

- Brief description of changes
- Files modified
- Test results
```

Example:
```
Feature: Role-Based Landing Page (Prompt 1)

- Added LandingPage.jsx with Recruiter/Candidate cards
- Updated routes: /recruiter/login, /candidate/login
- Added role field to JWT token
- Added User.role field to backend

Test: Verified landing page renders, role routing works
```

---

## SUCCESS CRITERIA

### Demo Ready (May 9)

- [ ] All 6 features implemented
- [ ] /skill2 runs without errors
- [ ] Live Proof Mode WebSocket works
- [ ] PIIE scores generate correctly
- [ ] Mock Prep generates questions + scores
- [ ] No console errors
- [ ] No backend exceptions
- [ ] All tests pass (unit + integration)
- [ ] Demo script rehearsed 3 times

### Invigilator Approval

- [ ] Invigilator sees concrete differentiation vs LeetCode + Zoom
- [ ] Trust model explained (expected answers locked at generation)
- [ ] Scenario unification demonstrated (same context → multiple features)
- [ ] Live Proof Mode wow factor: video + code + score
- [ ] Q&A answered with confidence (use INVIGILATOR_QA_DEFENSE.md)

---

## RESOURCES

### Documentation
- **SKILL2_STRATEGIC_ANALYSIS.md** – Strategic context, why we built each feature
- **SKILL2_COPILOT_PROMPTS.md** – Copy-paste Copilot prompts for each feature
- **INVIGILATOR_QA_DEFENSE.md** – Answers to likely questions
- **SKILL2_ROADMAP.md** (this file) – Implementation checklist and timeline

### Code
- **Existing /skill** – Reference for patterns, API design, existing features
- **Copilot Chat** – Use prompts from SKILL2_COPILOT_PROMPTS.md verbatim
- **GitHub Docs** – GitHub REST API v3 for PIIE implementation

### Tools
- **Git** – Version control
- **Maven** – Java backend build
- **npm** – Frontend build
- **curl** – API testing

---

## FINAL THOUGHTS

You've built SkillProof in /skill. It works. Your invigilator wants to see evolution.

/skill2 is that evolution. Not a rewrite—a focused enhancement that directly addresses concerns:

1. **Trust through determinism** (expected answers locked)
2. **Context through scenarios** (job-driven, not random)
3. **Differentiation through integration** (Live Proof Mode)

Execute this roadmap, practice your Q&A, and deliver with confidence.

**Two weeks. You've got this.**

---

**Last Updated:** April 25, 2026  
**Next Update:** May 9, 2026 (after demo)

