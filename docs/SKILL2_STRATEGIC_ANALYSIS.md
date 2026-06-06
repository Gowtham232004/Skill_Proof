# SkillProof /skill2 – Strategic Analysis & Decision Framework

**Date:** April 25, 2026  
**Status:** Experimental direction for next 2 weeks  
**Folder:** `/skill2` (copy of /skill, do NOT modify /skill)  
**Audience:** Invigilator Q&A, Copilot implementation specs

---

## EXECUTIVE SUMMARY: What Your Invigilator Actually Said

Your invigilator raised **three core concerns**:

| Concern | Invigilator's Exact Point | Your Current Weakness | /skill2 Fix |
|---------|-------------------------|----------------------|------------|
| **Circular Evaluation** | "AI generates Q → AI evaluates A. How do you validate AI evaluation?" | No ground truth; pure LLM scoring | Store expected answers at generation time. Make evaluation deterministic. |
| **Random Question Problem** | "5 random questions from GitHub code don't prove job readiness." | Questions generated in isolation, no job context | Create Scenarios: Recruiter defines job role + skills. Questions generated from that context. |
| **Resume Trust Gap** | "What if candidate claims Java Spring Boot but has no actual GitHub project?" | No pre-check; candidates enter platform unvetted | Pre-Interview Intelligence Engine (PIIE): Auto-verify resume claims against GitHub before interview. |
| **No Unique Workflow** | "Why use your platform vs LeetCode + Zoom + LinkedIn?" | Video + challenges are separate features | Live Proof Mode: Video + Monaco editor + real-time test score in ONE screen. Speech-to-text overlay. |
| **No Real-World Practice** | "How do candidates prepare without being tested?" | Only the final interview matters | Mock Interview Prep: Candidate practices on THEIR OWN GitHub projects with generated questions. |

---

## PART 1: HONEST REALITY CHECK – What ChatGPT & DeepSeek Got Right & Wrong

### 1.1 — ChatGPT's First Message: "Evidence-Based Evaluation"

**What It Got Right:**
- ✅ AI generation alone is not sufficient for trust
- ✅ Evaluation must tie to deterministic outputs (test cases, ground truth bug)
- ✅ Quick Challenge scoring needs keyword + code reference matching
- ✅ Live Interview can track typing, errors, speech

**What It Missed:**
- ❌ Didn't specify HOW to store expected answers (should be done at generation time, not evaluation time)
- ❌ Didn't link this to a unified "Scenario" that ties all features together
- ❌ Speech-to-text → concept matching is vague; needs pre-defined expected concepts

**Bottom Line:** The direction is correct. The execution spec was incomplete.

---

### 1.2 — ChatGPT's Second Message: "4 Safe Input Modes"

**What It Got Right:**
- ✅ Companies will NOT upload private code (IP/security risk)
- ✅ 4 modes (Public Repo, Snippet, Synthetic, Job-Only) solve the "no code" problem
- ✅ Reframing as "company-aware simulation without data exposure" is credible

**What It Missed:**
- ❌ Didn't explain how each mode produces a "Scenario context" for downstream evaluation
- ❌ Didn't clarify that synthetic code mode needs careful prompt design to generate realistic, modifiable code with known correct solutions
- ❌ No mention of fallback when none of these modes apply

**Bottom Line:** Valid adoption strategy. But it's just input collection—doesn't guarantee deterministic scoring.

---

### 1.3 — ChatGPT's Third Message: "Pre-Interview Intelligence Engine"

**What It Got Right:**
- ✅ Resume parsing + GitHub verification is a REAL pain point in hiring
- ✅ Transparent scoring (not a black box) is critical for recruiter trust
- ✅ Recruiter dashboard with Proceed / Review / Skip buttons is the right UX
- ✅ Never block candidates; just inform the recruiter

**What It Missed:**
- ❌ PIIE is positioned as standalone, not integrated into the rest of platform
- ❌ After PIIE verifies a candidate, the system should automatically feed that candidate's verified skills into job-based scenario generation
- ❌ No mention of what happens when candidate has no GitHub (graceful fallback)

**Bottom Line:** PIIE is strong but isolated. It needs to hand off to Live Proof Mode and Mock Prep.

---

### 1.4 — Your Own Idea: "Technical Team Approve Button"

**What It Got Right:**
- ✅ Instinct that unvetted candidates waste recruiter time is valid
- ✅ Filtering before interview is a real problem

**What It Got Wrong:**
- ❌ **Manual approval is not scalable.** With 500+ applicants, no tech team reviews each GitHub manually.
- ❌ Creates a bottleneck and kills product adoption (candidates get frustrated waiting for approval)
- ❌ Introduces bias: who decides "good enough"? The manual approver, not transparent rules.

**The Fix:** PIIE auto-scores everything (rule-based, transparent). Recruiter sees rankings and clicks. NO manual gate. That IS the filter.

---

## PART 2: The Missing Piece – "Scenario as First-Class Object"

All features in /skill2 must flow from a single **Scenario** created by the recruiter. Without this, features are disconnected toys.

### 2.1 — What Is a Scenario?

```
Scenario {
  id: UUID
  recruiter_id: int
  job_title: str              // e.g., "Senior Backend Engineer"
  required_skills: List       // ["Java", "Spring Boot", "Microservices", "PostgreSQL"]
  experience_level: str       // JUNIOR | MID | SENIOR
  
  data_source_mode: str       // PUBLIC_REPO | SNIPPET | JOB_ONLY | SYNTHETIC
  data_source_value: str      // repo URL, code snippet, or JD text
  
  generated_context: str      // extracted classes, methods, identifiers (pseudo-RAG)
  expected_answers: Dict      // question_id → {keywords, ideal_code, ground_truth_bug}
  
  created_tasks: List         // IDs of challenges, PR reviews, live tasks
  status: str                 // DRAFT | ACTIVE | CLOSED
}
```

### 2.2 — How Features Consume Scenario

| Feature | What It Does | Input from Scenario | Expected Output |
|---------|-------------|---------------------|-----------------|
| **Coding Challenge** | Generate a task | job_title + skills + data_source → generated test cases | Candidate code vs test cases (deterministic) |
| **PR Review** | Create buggy code | generated_context + expected_answers → inject bug | Candidate comments vs ground_truth_bug (deterministic) |
| **Quick Challenge** | 1 question from repo | generated_context → pick random identifier | Candidate answer vs expected_keywords (semantic match) |
| **Live Task** | Real-time interview | job_title + skills → create task on the fly | Code + speech vs expected_concepts (hybrid) |
| **Mock Prep** | Candidate practice | candidate's own GitHub → same pipeline as above | Practice score + feedback |

**Without Scenario:**
Features generate questions in isolation → AI generates answers in isolation → AI evaluates in isolation → circular, untrustworthy.

**With Scenario:**
Recruiter defines once → ALL features read the same context → evaluation stored upfront → scoring is deterministic and auditable.

---

## PART 3: The Four Input Modes (Solving "No Private Code")

### 3.1 — Mode: PUBLIC_REPO

**When:** Candidate has a public GitHub repo OR recruiter picks an open-source project.

**Process:**
```
1. Fetch repo via GitHub API
2. Extract class names, method signatures, identifiers (pseudo-RAG)
3. Generate 5 interview questions targeting those identifiers
4. Store expected_keywords for each question
5. Create coding challenge from methods + test cases
6. Create PR review: pick a method, inject a subtle bug, store correct version
```

**Evaluation:**
- Candidate answers checked against stored expected_keywords
- PR review compared against stored ground_truth_bug
- **Deterministic.**

**Fallback:** If repo is private or doesn't exist, switch mode to SNIPPET or JOB_ONLY.

---

### 3.2 — Mode: SNIPPET

**When:** Recruiter has a non-sensitive code snippet (a controller, a method, a service class).

**Process:**
```
1. Recruiter pastes snippet into form
2. System parses it (class name, method names)
3. Generate questions targeting those functions
4. Store expected concepts from the snippet
```

**Evaluation:**
- Answer must reference snippet identifiers
- Score: keyword overlap + semantic matching against expected_concepts

**Advantage:** No full codebase exposure. Still grounded. Safe for confidential code.

---

### 3.3 — Mode: JOB_ONLY

**When:** No code available. Only job description and skills.

**Process:**
```
1. Recruiter enters: Job Title, Required Skills, Experience Level, JD text
2. System generates SYNTHETIC code that matches the stack
   Example: "Spring Boot API for Order Management" → generates OrderService with controller, repository, DTO
3. Injects a realistic bug (e.g., N+1 query, missing @Transactional, security flaw)
4. Stores correct code + bug description + test cases
```

**Evaluation:**
- Candidate fixes the bug or completes the challenge
- Compared against stored correct version
- **Deterministic.**

**Fallback:** When GitHub API fails or candidate refuses auth.

---

### 3.4 — Mode: SYNTHETIC

**When:** Recruiter wants to simulate their company environment without exposing any real code.

**Process:**
```
1. Recruiter enters company context:
   - Company name: "E-commerce platform"
   - Tech stack: Java, Spring Boot, MySQL, Redis
   - Problem domain: "Payment processing microservice"
   
2. System prompts Groq LLM:
   "Generate a realistic Java Spring Boot microservice for payment processing.
    Include: @Service with business logic, @Repository with query methods,
    Controller with REST endpoints, one intentional bug (N+1 query or missing validation).
    Return: full code + correct version + bug description."
    
3. Code generated + stored. Bug injected.
```

**Evaluation:**
- Candidate implements missing feature or fixes bug
- Compared against stored correct solution
- **Deterministic.**

**Why This Matters:** Recruiter gets a realistic scenario, candidate doesn't see company secrets, evaluation is still grounded.

---

## PART 4: Pre-Interview Intelligence Engine (PIIE)

### 4.1 — Why PIIE Matters

Your invigilator asked: *"What if a candidate claims to have built a Spring Boot microservice but has no GitHub?"*

**Answer:** PIIE checks, automatically and instantly.

### 4.2 — PIIE Score Breakdown (Rule-Based, 100 Points)

| Check | Points | How It Works | Fallback |
|-------|--------|-------------|----------|
| GitHub account linked | 10 | Candidate provides username; system fetches profile | 0 pts, "GitHub Not Linked" |
| Resume skills vs JD match | 25 | Extract skills from resume text; compare vs JD required skills (keyword overlap) | 0 pts, "Unverified" |
| Project claimed in resume exists in GitHub | 20 | For each project name, check GitHub API if repo exists under username | 0 pts, "Project Not Found" |
| Repo is not a clone/fork | 10 | GitHub API fork field check | 0 pts, "Forked" |
| Primary language matches JD | 15 | GitHub reports language %; matches JD stack (e.g., Java > 40% for Java role) | Partial credit if some match |
| Commit activity (last 90 days) | 10 | GitHub API contributions; >10 commits = active | 0 pts, "Low Activity" |
| PR / Issue participation | 10 | Check if candidate has PRs/issues in repos (shows collaboration) | 0 pts, "No Collaboration" |
| **TOTAL** | **100** | Sum of all checks | **Minimum 0** |

### 4.3 — PIIE Output (Recruiter View)

```
Candidate: John Doe
PIIE Score: 78/100 ⭐⭐⭐

Breakdown:
✅ GitHub Linked                      +10/10   (john-doe found)
✅ Skills Match (Java, Spring)        +20/25   (Matched: Java, Spring; Missing: Kubernetes)
✅ Project "MyAPI" exists             +20/20   (repo found: john-doe/MyAPI)
❌ Original work (not forked)         +0/10    (Forked from company-api; flagged)
✅ Java usage: 68%                    +15/15   (Exceeds 40% threshold)
✅ Recent commits: 24 in 90 days      +10/10   (Active contributor)
✅ PR participation                   +3/10    (2 PRs reviewed; partial credit)

⚠️ FLAGS:
   - "Project MyAPI is a fork; may not be original work"
   - "Missing Kubernetes mentioned in JD"

RECRUITER ACTION:
  [Proceed to Interview] [Needs Review] [Skip]
```

### 4.4 — PIIE Output (Candidate View – Friendly Version)

```
Your Profile Analysis
Score: 78/100 ✨

What's Strong:
✅ Your Java project is recognized and active
✅ Good commit frequency shows consistent work

Areas to Improve:
📚 Add Kubernetes projects to match job requirements
🔄 Consider contributing to open-source (increases collaboration score)

Tip: If MyAPI is a fork, clarify your contributions in the cover letter.
```

**Key:** Candidates NEVER blocked. They see improvement tips. Recruiter sees full breakdown.

---

## PART 5: Job-Scenario Engine – The Unifying Layer

### 5.1 — Recruiter Creates Scenario (5-Step Wizard)

**Step 1: Job Details**
```
Job Title: "Senior Backend Engineer"
Required Skills: ["Java", "Spring Boot", "Microservices", "PostgreSQL"]
Experience Level: MID | SENIOR
```

**Step 2: Choose Data Source Mode**
```
4 cards:
  1. Public GitHub Repo         (your code)
  2. Code Snippet               (paste code)
  3. Job Description Only       (no code)
  4. Synthetic Simulation       (AI-generated)
```

**Step 3: Input Based on Mode**
```
If Public Repo:  [GitHub URL input field]
If Snippet:      [Code textarea]
If Job Only:     [Additional JD details]
If Synthetic:    [Click "Generate"]
```

**Step 4: Preview Generated Context**
```
System shows:
  - Extracted identifiers: Classes, methods, key patterns
  - Sample questions it will generate
  - Expected test cases for challenges
```

**Step 5: Publish Scenario**
```
System creates:
  ✓ 5 Interview Questions (with expected_keywords stored)
  ✓ 1 Coding Challenge (with test cases stored)
  ✓ 1 PR Review Bug (with ground_truth_bug stored)
  ✓ 2 Live Interview Tasks (with expected_concepts stored)
  
Candidate invite link generated.
```

### 5.2 — Timeline: Scenario → All Features

```
                     [Scenario Created]
                             │
              ┌──────────────┼──────────────┐
              │              │              │
              ▼              ▼              ▼
       Coding Challenge   PR Review     Quick Challenge
       (test cases)      (ground truth)  (keywords)
              │              │              │
              ▼              ▼              ▼
        ┌─────────────────────────────────────┐
        │      Live Proof Mode                │
        │  (video + code + real-time score)   │
        └─────────────────────────────────────┘
              │
              ▼
        ┌─────────────────────────────────────┐
        │   Candidate Mock Prep (before live) │
        │  (practice from own GitHub)         │
        └─────────────────────────────────────┘
              │
              ▼
        ┌─────────────────────────────────────┐
        │    Final Badge + Report             │
        │  (all evaluation data stored)       │
        └─────────────────────────────────────┘
```

---

## PART 6: Live Proof Mode – Your Killer Feature

### 6.1 — What Makes It Unique vs Zoom + LeetCode

| Aspect | Zoom | LeetCode | SkillProof Live Proof Mode |
|--------|------|----------|---------------------------|
| Video | ✅ | ❌ | ✅ Embedded Jitsi |
| Code Editor | ❌ | ✅ | ✅ Monaco (shared sync) |
| Test Execution | ❌ | ✅ | ✅ Real-time feedback |
| Recruiter Sees Code | ❌ | ❌ | ✅ Live mirror (WebSocket) |
| Speech-to-Text | ❌ | ❌ | ✅ Browser Web Speech API |
| Concept Matching | ❌ | ❌ | ✅ Transcript vs expected concepts |
| Score Live | ❌ | ✅ | ✅ Updates in real-time |
| Context from Job | ❌ | ❌ | ✅ Every challenge tied to Scenario |

**The Differentiator:** Recruiter watches the candidate CODE, SPEAK, and GET SCORED—all on one screen. No context switching.

### 6.2 — Screen Layout

```
┌─────────────────────────────────────────────────────────────────┐
│                         LIVE PROOF MODE                         │
├─────────────────────────┬───────────────────────────────────────┤
│                         │                                       │
│   VIDEO CALL (40%)      │      CODE EDITOR + SCORE (60%)        │
│  ┌─────────────────┐    │  ┌──────────────────────────────────┐│
│  │ Jitsi Embedded  │    │  │ Monaco Editor (shared, synced)   ││
│  │                 │    │  │                                   ││
│  │ [Candidate cam] │    │  │ public class OrderService {      ││
│  │ [Recruiter mic] │    │  │     @Transactional               ││
│  │                 │    │  │     public void process() {}     ││
│  └─────────────────┘    │  │                                   ││
│                         │  └──────────────────────────────────┘│
│  Speech Transcript:     │                                       │
│  "I use @Transactional  │  [Run Code] → Tests: 3/4 PASS (75%) │
│   for atomic updates"   │                                       │
│                         │  CONCEPTS MATCHED:                   │
│                         │  ✅ @Transactional (found)           │
│                         │  ⚠️  Atomic updates (inferred)      │
│                         │  ❌ Thread safety (not mentioned)   │
│                         │                                       │
└─────────────────────────┴───────────────────────────────────────┘
```

### 6.3 — Real-Time Events (WebSocket)

**Candidate Types:**
```json
{
  "type": "code_update",
  "code": "public class OrderService { ... }",
  "timestamp": 1234567890
}
```
→ Recruiter sees code update instantly

**Candidate Clicks Run:**
```json
{
  "type": "test_result",
  "passed": 3,
  "total": 4,
  "score": 75,
  "feedback": "N+1 query detected in test 4"
}
```
→ Score bar updates live

**Candidate Speaks:**
```json
{
  "type": "speech_text",
  "transcript": "I use @Transactional for atomicity"
}
```
→ Recruiter sees transcript + concept matches

---

## PART 7: Mock Interview Prep from GitHub Projects

### 7.1 — Why This Matters

Your invigilator asked: *"How do candidates prepare for the interview?"*

Current answer: They don't. They take the test, live on camera.

**New answer:** They practice on their OWN GitHub projects first.

### 7.2 — Candidate Mock Prep Flow

**Step 1: Connect GitHub**
```
Candidate clicks "Connect GitHub" → OAuth → repos fetched
```

**Step 2: Select Repo**
```
Dropdown: Select one of your repos
Example: "MyAPI", "E-Commerce Platform", "CLI Tool"
```

**Step 3: Choose Mode**
```
Quick Practice     (5 questions, no timer, feedback only)
Full Mock          (timed, with follow-ups, score saved)
```

**Step 4: System Generates Questions**
```
System extracts from candidate's code:
  - Class names
  - Method signatures
  - Design patterns detected
  
Groq generates 5 questions targeting those identifiers.
Expected keywords stored for each question.

Example: "OrderService.java"
Q1: "Explain the relationship between @Transactional and atomicity. Reference a method from this code."
Q2: "Why did you use @Async here instead of threading?"
Q3: ...
```

**Step 5: Candidate Answers**
```
Q1 Answer (textarea):
"@Transactional ensures all queries in processOrder() succeed together or rollback.
 Without it, if payment fails after order insert, we'd have orphaned records."
 
Score: 85/100
Matched Keywords: ["@Transactional", "atomicity", "rollback"]
Missed: ["ACID properties"]
Feedback: "Strong answer. Mention ACID for completeness."
```

**Step 6: Report**
```
Mock Session Report
Repo: MyAPI
Date: 2026-04-25
Mode: Full Mock

Scores:
  Q1: 85/100 (Strong - transactions understood)
  Q2: 92/100 (Excellent - async patterns)
  Q3: 70/100 (Weak - missing security context)
  Q4: 88/100 (Good)
  Q5: 79/100 (Fair)

Average: 82/100

Areas to Study:
  📚 Security patterns (@PreAuthorize, JWT validation)
  📚 ACID properties in depth
  
Ready for Interview: YES
```

### 7.3 — Why This Is Unique

**LeetCode:** "Solve this algorithm problem (unrelated to your job)."  
**SkillProof Mock Prep:** "Explain YOUR OWN CODE as if I'm a code reviewer."

If a candidate claims to have built an OrderService microservice, they MUST be able to explain it. If they cannot, they didn't write it. Proof of authorship.

---

## PART 8: Role-Based Landing Page (Recruiter vs Candidate Split)

### 8.1 — First Screen

```
┌──────────────────────────────────────────────────┐
│                  SkillProof                      │
│                                                  │
│         Who are you today?                       │
│                                                  │
│  ┌──────────────────┐  ┌──────────────────┐    │
│  │   I'm Hiring     │  │   I'm Looking    │    │
│  │                  │  │   for Work       │    │
│  │ 👔 Recruiter     │  │                  │    │
│  │ Create scenarios │  │ 💼 Candidate    │    │
│  │ Verify candidates│  │ Practice & apply │    │
│  │ Make offers      │  │ Earn badges      │    │
│  │                  │  │                  │    │
│  └──────────────────┘  └──────────────────┘    │
│      [Login]              [Login]               │
└──────────────────────────────────────────────────┘
```

### 8.2 — Routes & Navigation

**Recruiter Path:**
```
/recruiter/login → /recruiter/dashboard
  ├─ /recruiter/scenario/new       (Create job scenario)
  ├─ /recruiter/candidates/{jobId} (View applicants with PIIE scores)
  ├─ /recruiter/live/{roomId}      (Conduct Live Proof Mode)
  └─ /recruiter/reports            (View all badges + decisions)
```

**Candidate Path:**
```
/candidate/login → /candidate/home
  ├─ /candidate/mock-prep          (Practice from own GitHub)
  ├─ /candidate/piie-report        (View your authenticity score)
  ├─ /candidate/applied-jobs       (Jobs you've applied to)
  ├─ /candidate/live/{roomId}      (Join live interview)
  └─ /candidate/my-badges          (Badges earned)
```

---

## PART 9: Implementation Priority (4 Prompts for Copilot)

### 9.1 — What NOT to Do

🚫 **DO NOT modify /skill folder.** It is frozen for demo.
🚫 **DO NOT delete /skill.** Keep it as backup.
✅ **Copy entire /skill to /skill2 first.**
✅ **All changes go in /skill2 only.**

### 9.2 — Order of Implementation

| # | Feature | Effort | Why First? |
|---|---------|--------|-----------|
| 1 | **Role-Based Landing Page** | 1 day | Everything depends on knowing the user role |
| 2 | **Scenario Creation Page** | 2 days | All challenges read from Scenario |
| 3 | **PIIE Analysis Engine** | 2 days | Highest visual impact; solves "resume trust" |
| 4 | **Mock Interview Prep** | 2 days | Reuses existing question pipeline; candidate-facing impact |
| 5 | **Live Proof Mode (WebSocket + Monaco)** | 3 days | The killer feature; do after others stabilize |
| 6 | **Speech-to-Text** | 4 hours | Browser API; add last |

**Total:** ~9 days of work (fits in 2 weeks with testing)

---

## PART 10: Key Decisions Before Implementation

### 10.1 — Should Candidates Be Blocked?

**❌ NO. Never block.**

Why: Creates friction, kills adoption, introduces bias.

**Instead:** PIIE scores everyone transparently. Recruiter decides to proceed or skip. Candidate can see their report and improve.

### 10.2 — Should Manual Approval Exist?

**❌ NO. It doesn't scale.**

With 500+ applicants, manual review is a bottleneck. Replace with AI auto-scoring (rule-based, transparent).

**Recruiter Review Mode:** Optional advanced view for edge cases. Not a blocker.

### 10.3 — What If Candidate Has No GitHub?

**Graceful fallback:**
```
1. Ask for alternative (LinkedIn, portfolio, code snippet)
2. Mark as "Limited Evaluation"
3. Recruiter can still proceed
4. Use Job-Based or Synthetic mode for interview
```

### 10.4 — What If Code Generation Fails?

**Fallback is mandatory:**
```
1. AI generates synthetic code → fail?
2. Use deterministic rule-based fallback:
   "Check if input string contains identifier prefixes from code"
3. This always works; always runnable.
```

---

## PART 11: Invigilator's Likely Follow-Up Questions & Your Answers

### Q1: "How is PIIE different from LinkedIn or GitHub profile crawlers?"

**Your Answer:**
```
LinkedIn and GitHub crawlers are data aggregators; they show what's publicly visible.
PIIE is a verification engine:

1. It extracts CLAIMED skills from resume text
2. It checks if those CLAIMS match actual GitHub activity
3. It flags mismatches: "Claims Java but 0% Java code", "Claims 5 years but <10 commits/year"
4. It produces a transparent SCORE, not just data

The recruiter sees: "Candidate claims Spring Boot. Actually has 68% Java + 12 Spring Boot repos. 
Score: 85/100. Flag: Limited recent activity."

That's actionable. LinkedIn isn't.
```

### Q2: "But still, if evaluation is AI-based (even with expected answers), how is it trustworthy?"

**Your Answer:**
```
We have THREE layers of evaluation, not just AI:

Layer 1: Deterministic (test cases)
  Coding Challenge: Candidate's code runs against hidden test cases.
  Pass/Fail. Deterministic. No AI guessing.

Layer 2: Ground Truth (stored bug)
  PR Review: Candidate reviews code with ONE injected bug.
  We know the bug. Candidate's answer compared to ground truth.
  Deterministic.

Layer 3: Bounded LLM (with rubric)
  Quick Challenge + Live Question: Candidate answer checked against
  stored expected_keywords + concepts.
  LLM acts as a semantic matcher, not a judge.
  We pre-define what's "correct" at generation time.

The key: We NEVER re-evaluate at scoring time. Expected answers are LOCKED at generation time.
This makes scoring repeatable and auditable.
```

### Q3: "Why should a candidate use your platform over just sending code to the recruiter?"

**Your Answer:**
```
Because SkillProof is FASTER and SAFER for both:

Candidate:
  - Set up once, apply to many jobs
  - Earn reusable badges
  - Practice on own code first (mock prep)
  - No video fatigue; async options available

Recruiter:
  - PIIE auto-verifies resume (saves 10 min per candidate)
  - All evaluation in one screen (video + code + score)
  - Deterministic scoring (no debate on subjective interpretation)
  - Full audit trail (every action logged)
  - No need to run code locally or set up environments

For a team hiring 100 candidates:
  Without SkillProof: 100 × (10 min screening + 30 min interview + manual setup) = 67 hours
  With SkillProof: 100 × (2 min auto-verify + 20 min live session) = 37 hours

That's 30 hours saved. At $100/hour recruiter time = $3,000 saved per hiring round.
```

### Q4: "What if a candidate games the system? E.g., they copy-paste code into their GitHub right before applying?"

**Your Answer:**
```
We can detect this via GitHub API's commit history:
1. Check commit dates for all repos
2. Flag repos with RECENT commits on old projects as suspicious
3. Show recruiter: "This repo was touched 2 hours before application. Flag: Possible setup."

The recruiter then decides: conduct a quick verbal code review in the live session.
Candidate explains the code under pressure → if they didn't write it, they'll struggle.

Also, we're not automating rejection. We're surfacing signals. Human judgment still applies.
```

### Q5: "Speech-to-text + concept matching – how accurate is it?"

**Your Answer:**
```
Web Speech API (browser native) has ~90% accuracy in English, less in noisy environments.

But we're NOT relying solely on speech:
1. Transcript is one input
2. Code on screen is another input
3. Test results are a third input

Recruiter sees all three overlaid. If speech is noisy, code clarity compensates.

Also, it's a BONUS signal, not a gate. If a candidate codes well but speaks poorly,
they still pass. The platform informs the recruiter; recruiter decides.
```

---

## PART 12: What Happens After /skill2 Demo (2 Weeks Out)

### 12.1 — Future Phases (Not in /skill2 Scope)

| Phase | Feature | Why Later |
|-------|---------|-----------|
| Phase 5 | Candidate Comparison Matrix | Requires multiple badges; slows down demo |
| Phase 6 | Email Notifications | Backend complexity; not core to demo |
| Phase 7 | Advanced Calibration (false positives) | Requires production data; early-stage not applicable |

### 12.2 — Post-Demo Roadmap

```
Week 3-4:    Collect feedback from invigilator + testers
Week 5-6:    Polish UI/UX based on feedback
Week 7-8:    Real candidate pilot test (20-30 users)
Week 9-10:   Analyze results, adjust PIIE scoring rules
Week 11-12:  Prepare for final demo + viva defense
```

---

## FINAL DECISION TREE: For Each Question in Demo

```
Q: "Can candidates enter without GitHub?"
├─ YES
└─ Fallback: Job-Only or Synthetic mode

Q: "How do you prevent cheating?"
├─ PIIE flags suspicious activity
├─ Recruiter does final verification
└─ Deterministic evaluation removes subjectivity

Q: "Is this better than LeetCode?"
├─ For generic skills? NO
├─ For company-specific verification? YES
└─ Unique: Grounded in candidate's actual code

Q: "Can I use your platform for my hiring?"
├─ YES, starting today
├─ Set up scenario → invite candidate → conduct live session
└─ Badge ready in 24 hours
```

---

## SUMMARY: What /skill2 Solves

| Your Invigilator Said | /skill (Current) | /skill2 (New) |
|----------------------|------------------|---------------|
| "How do you validate AI evaluation?" | Pure LLM scoring | Expected answers stored at generation time. Deterministic. |
| "5 random questions don't prove job readiness." | Questions in isolation | Scenario unifies all challenges. Job-grounded. |
| "What if no GitHub?" | Breaks | 4 input modes. Job-Only or Synthetic always works. |
| "Why not just use Zoom + LeetCode?" | Two separate tools | Live Proof Mode: video + code + score in one screen. |
| "How do candidates prepare?" | They don't | Mock Prep: practice on own GitHub projects first. |
| "Resume says Java but no evidence?" | No pre-check | PIIE auto-verifies. Score: 0-100, transparent. |

---

**Next Step:** Copy /skill to /skill2, then hand this document to Copilot with the implementation prompts in Part 11.

