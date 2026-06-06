# SkillProof – Invigilator Q&A Defense Guide

**Purpose:** Anticipated questions during final presentation + answers you should give  
**Use this during:** Viva defense, final demo, panel Q&A  
**Tone:** Confident, data-driven, honest about tradeoffs

---

## SECTION 1: Trust & Evaluation Credibility

### Q1: "Your system generates questions with AI, then evaluates answers with AI. That's circular. How do you break the circle?"

**Your Answer (30 seconds):**

"We solve this by separating **generation time** from **evaluation time**. 

At generation time, when we create a question from the candidate's GitHub code, we **lock down** the expected answer: exact keywords, code patterns, concepts. This is stored in the database.

At evaluation time, when the candidate submits their answer, we **never re-generate** the expected answer. We compare their response against what we locked down earlier.

This makes evaluation deterministic and auditable. The score is not another AI guess—it's a semantic match against pre-defined ground truth.

For coding challenges, it's even stronger: test cases are deterministic. If the code passes 3 out of 4 tests, that's fact, not opinion."

---

### Q2: "But what about soft skills? Coding challenges are easy to score—how do you objectively evaluate a candidate's explanation or reasoning?"

**Your Answer (45 seconds):**

"Great question. We layer the evaluation:

**Layer 1 – Deterministic (Pass/Fail):**
Coding challenge: test cases. Exact.

**Layer 2 – Ground Truth:**
PR Code Review: we inject ONE specific bug, store the correct fix, compare candidate's review against it.

**Layer 3 – Bounded LLM:**
Quick Challenge and Live Interview questions: we store **expected_keywords** and **expected_concepts** at question generation time. Then we use semantic matching—not LLM judgment—to score. The LLM is a tool for matching, not deciding.

**Layer 4 – Human Verification:**
Live Proof Mode. The recruiter watches the candidate CODE and SPEAK in real-time. If something is off, the recruiter makes the final call.

So soft skills are NOT evaluated by AI alone. The recruiter's judgment is the final layer. We just provide the data."

---

### Q3: "How do you prevent a candidate from writing code during the interview, copying from Stack Overflow, or using ChatGPT?"

**Your Answer (60 seconds):**

"This is about trust infrastructure, not just technology.

**Prevention:**

1. **Time Limit:** Candidate has 30 minutes to write and run code. Stack Overflow lookup is slower than thinking.

2. **Repo-Grounding:** Questions are generated from THEIR code, not generic problems. If the candidate uses ChatGPT to write an answer about their own code, they have to have actually built that code. They know it better than ChatGPT does.

3. **Follow-Up Questions:** In live mode, recruiter can ask follow-up questions instantly. If the candidate doesn't understand their own code, it's obvious.

4. **Integrity Signals:** We log tab switches, copy/paste events, time spent. These are flags for the recruiter, not auto-failures.

5. **PIIE Pre-Check:** Before even entering a technical interview, PIIE verifies the candidate's GitHub is authentic. Commit history is checked. Repos that were touched 2 hours before application are flagged.

**Honest Truth:** You can't prevent all cheating with technology. At some point, the recruiter has to make a judgment call. We just give you way better data to make that call."

---

### Q4: "What if a candidate's GitHub repo is a fork or cloned project? How do you handle that?"

**Your Answer (45 seconds):**

"PIIE detects it.

When we analyze a candidate's GitHub profile:
- If repo.fork == true (GitHub API), we flag it: 'This is a forked repo. Zero points for originality.'
- If a repo has many identical files to a well-known open-source project, we can flag it.

But we don't auto-block. The recruiter sees: 'Candidate claims to have built OrderAPI. GitHub shows fork of company-OrderAPI. PIIE Score: 45/100.'

The recruiter then has context. They can:
- Skip (likely fraudulent)
- Needs Review (maybe they contributed but it's marked as fork)
- Ask follow-up in interview (what specifically did you build?)

Again, PIIE is a data layer. Human decision-making is final."

---

## SECTION 2: Product Differentiation & Adoption

### Q5: "Why would a recruiter use this instead of just scheduling a Zoom call and asking the candidate to share their screen?"

**Your Answer (90 seconds):**

"Efficiency + Data + Defensibility.

**Efficiency:**
- Zoom + manual question prep + manual note-taking: ~30 min per candidate
- SkillProof PIIE + Live Proof Mode: ~15 min per candidate
- Savings: For hiring 100 developers = 25 hours recruiter time = $2,500

**Data:**
- Zoom: subjective notes, no replay, no scoring
- SkillProof: Structured breakdown, replay video, test results, concept matches, speech transcript
- When the recruiter needs to justify an offer or rejection, they have an audit trail

**Defensibility:**
- 'Why didn't you hire this candidate?' Recruiter says 'Look at their PIIE report, their Live Proof score, their mock prep results.'
- Reduces bias because scoring is transparent and rule-based

**Killer Feature – Live Proof Mode:**
This is unique. Video + shared code editor + real-time test results in one screen. Zoom doesn't have that. LeetCode doesn't have video. This combines both + speech-to-text + scoring.

For a hiring manager used to Zoom + manual question prep, SkillProof saves time and produces better data."

---

### Q6: "But companies won't upload their proprietary code to your platform. Doesn't that kill the product?"

**Your Answer (60 seconds):**

"100% true. No company uploads their IP.

But we have four safe alternatives:

**Mode 1 – Public Repo:**
'Show us your best public project.' Questions generated from GitHub. No private code shared.

**Mode 2 – Snippet Mode:**
Recruiter pastes a non-sensitive snippet (a single method or class). Questions generated from that. No full codebase exposure.

**Mode 3 – Job-Only Mode:**
Recruiter describes the job: 'We need a Spring Boot dev to build microservices.' We generate synthetic code that matches. Questions generated from synthetic code. Candidate solves/debugs synthetic challenges.

**Mode 4 – Synthetic Simulation:**
'Simulate our environment.' Recruiter describes company tech stack. AI generates realistic code (OrderService, PaymentGateway, etc.). Candidate works with that.

So the product NEVER requires company code. We simulate the environment safely.

In fact, this is an advantage: no candidate sees your real code before they're hired. Intellectual property stays protected."

---

### Q7: "This is just LeetCode + LinkedIn + Zoom. Why is it special?"

**Your Answer (120 seconds):**

"Fair. But look at the integration:

**LeetCode:** Generic algorithm problems. No job context. No tie to candidate's actual work.

**LinkedIn:** Profile + resume claims. No verification of claims. No coding.

**Zoom:** Video call. No structured evaluation. Recruiter writes manual notes.

**SkillProof – Integration:**
1. Candidate applies → PIIE verifies their claims against actual GitHub (what LinkedIn doesn't do)
2. Recruiter defines job → Scenario generates challenges tied to that job, not random algorithms (what LeetCode doesn't do)
3. Live interview → Video + shared code + real-time test scoring (what Zoom doesn't do)
4. All evaluation → Deterministic, grounded, auditable (what neither does)

**Specific Differentiators:**

| Feature | LeetCode | LinkedIn | Zoom | SkillProof |
|---------|----------|----------|------|-----------|
| Resume verification | ❌ | ❌ | ❌ | ✅ (PIIE) |
| Job-grounded questions | ❌ | ❌ | ❌ | ✅ (Scenario) |
| Code + video in one screen | ❌ | ❌ | ❌ | ✅ (Live Proof) |
| Deterministic scoring | ✅ | ❌ | ❌ | ✅ (Test cases + ground truth) |
| Candidate mock prep | ❌ | ❌ | ❌ | ✅ (from own GitHub) |
| Candidate authenticity score | ❌ | Partial | ❌ | ✅ (PIIE: 0-100) |
| Full audit trail | ❌ | ❌ | ❌ | ✅ (stored) |

The magic is the **integration**: one platform where everything connects and nothing falls through the cracks."

---

## SECTION 3: Technical Questions

### Q8: "Your Mock Prep lets candidates practice. Doesn't that bias the actual live interview? They'll already know the answer format."

**Your Answer (45 seconds):**

"Good catch. But we mitigate:

1. **Questions are generated from candidate's own code**, not fixed question banks.
2. **We don't repeat questions.** Mock Prep generates 5 questions from OrderService.java. Live Interview generates 5 NEW questions from DashboardController.java or AuthService.java (different files).
3. **Difficulty increases.** Mock is educational. Live is evaluation. Live questions reference more complex patterns.
4. **Follow-up questions are unscripted.** Recruiter can probe deeper based on live answers.

It's like practice exams before the SAT. You prepare using similar problems, but the actual exam has different problems. The preparation just makes candidates less nervous and more ready."

---

### Q9: "What's the latency on Live Proof Mode? If the WebSocket is laggy, the user experience falls apart."

**Your Answer (30 seconds):**

"Valid concern. WebSocket latency for code sync should be < 200ms for smooth UX.

We're using FastAPI with python-websockets (battle-tested library). For local demos, it's sub-50ms. For production, we'd need to:
- Use CDNs for WebSocket routing
- Add message batching if high volume
- Cache frequently-used data

For demo purposes and early-stage, sub-200ms is acceptable. If this becomes production scale, we optimize."

---

### Q10: "PIIE requires GitHub API calls. What if the candidate has a GitHub account but hasn't made it public or deleted old repos?"

**Your Answer (45 seconds):**

"PIIE is designed to surface signals, not block.

If GitHub API returns 'repo not found':
- PIIE doesn't fail. It flags: 'Project claimed in resume not found on GitHub.'
- Score reflects that: +0 pts for that check.
- But candidate is NOT blocked. Other checks still score.

If overall PIIE score is low (< 50), the recruiter sees:
- 'GitHub unavailable' badge
- 'Limited analysis' note
- Recommendation: 'REVIEW' (not 'SKIP')

Recruiter can still proceed. PIIE is data, not a gate."

---

## SECTION 4: Real-World Hiring Scenarios

### Q11: "What if a really talented developer has never used GitHub publicly? Or they do private contracting work?"

**Your Answer (60 seconds):**

"This is a real limitation we acknowledge upfront.

**Our Position:**
- PIIE requires public GitHub for verification. No GitHub = limited analysis.
- We don't block them. Recruiter can still interview.
- But it's a data gap we can't fill.

**Alternatives We Offer:**
1. Recruiter can choose **Snippet Mode**: candidate shares a piece of code (non-public work)
2. Recruiter can choose **Job-Only Mode**: no code required; evaluate via synthetic challenges
3. Recruiter can request portfolio links, LeetCode profile, or other evidence

**Honest Truth:**
SkillProof is optimized for developers with public portfolios. For deep-experience contractors with private work, you need a hybrid approach: PIIE for what it can verify, manual judgment for the rest.

We're not trying to be the only hiring tool. We're one data layer that saves you time for the 80% who have public GitHub."

---

### Q12: "During live interview, what if the candidate's code doesn't compile or run? Do they fail immediately?"

**Your Answer (60 seconds):**

"No auto-fail. But it's data.

**What Happens:**
1. Candidate writes code → clicks Run
2. Compiler error: 'missing import' or 'syntax error'
3. Error displayed to recruiter AND candidate
4. Candidate has time left to fix it and run again
5. Score reflects: 'Fixed after error' vs 'couldn't fix'

**Signal for Recruiter:**
- If candidate fixes quickly → shows debugging skill ✅
- If candidate can't fix → might be copy-pasted code without understanding ⚠️

**Timeline:**
We're not an online judge. Live interview has 20-30 min. If they spend 25 min fixing a syntax error, that's a bad sign. But it's observable.

Recruiter makes the call: Is this normal? Does the candidate seem panicked or methodical?"

---

### Q13: "What's the cost of running this at scale? Docker containers, GPU for LLM, etc."

**Your Answer (45 seconds):**

"Good business question. Costs:

1. **Docker containers:** Cheap (we use ephemeral containers, destroyed after each test)
2. **Groq LLM API:** We use Groq, not running our own GPU. ~$0.5 per 1M tokens. For 100 interviews per month: ~$10-20/mo
3. **GitHub API:** Free up to 5000 req/hr with token. No additional cost.
4. **WebSocket server:** FastAPI running single process; minimal CPU
5. **Storage:** Interview data + videos if captured; ~100GB per 1000 candidates

**Unit Economics:**
Per candidate: ~$1-2 for infrastructure  
Value to recruiter: $300+ (time saved)

This is viable. For B2B SaaS, we'd charge recruiters $50-200/month, which covers costs + margin."

---

## SECTION 5: Pivot to Strength

### Q14: "Isn't this overcomplicating hiring? A simple phone screen + take-home would be faster."

**Your Answer (90 seconds):**

"You're right that simple is good. But here's where it breaks:

**Phone Screen:**
- Inherently biased (how you speak, background noise, timezone)
- Subjective notes
- Takes recruiter time

**Take-Home:**
- Candidate submits code
- How do you know they wrote it? You don't.
- Grading is subjective

**SkillProof – Designed to Mitigate:**
- PIIE verifies authenticity upfront (did they actually write what's on GitHub?)
- Live Proof removes ambiguity (recruiter watches them code in real-time)
- Deterministic scoring (no 'feeling' about candidate; data-driven)
- Speed (15 min live session vs 2 hours take-home review)

**Honest Truth:**
SkillProof adds structure, not complexity. Yes, it's more than a phone call. But it's less friction than take-home + async reviews.

The goal is: hire the right person FASTER with BETTER DATA. If you just want simple, great—hire via gut feel. But when you need defensible, auditable hiring at scale, that requires structure."

---

## SECTION 6: Addressing Invigilator's Core Concern

### Q15: "Your project seems scattered—verification, challenges, live sessions, mock prep. What's the core value? What problem are you REALLY solving?"

**Your Answer (120 seconds – Important):**

"Excellent. Let me be precise.

**The Problem:**
Hiring managers CANNOT trust candidates' claims about their skills.

Why?
- Resume: self-reported, unverified
- Portfolio: maybe they didn't write it; maybe they copied
- Generic coding test: shows algorithm knowledge, not real-world ability
- Phone interview: subjective; depends on rapport

Result: Company wastes time interviewing unqualified candidates or misses qualified ones.

**What We Solve (Three Layers):**

Layer 1 – **Authenticity:** Does the candidate's resume match their actual GitHub?
→ PIIE answers this with data.

Layer 2 – **Job-Relevance:** Can the candidate do THIS job, in THIS company's stack?
→ Scenario answers this. Not abstract LeetCode—real job challenges.

Layer 3 – **Proof:** Can they SHOW they can code under observation?
→ Live Proof Mode answers this. Video + code + instant feedback.

**All Three Together = Hiring Confidence**

Without Layer 1, you're trusting a resume.
Without Layer 2, you're testing generic skills.
Without Layer 3, you're guessing if they can deliver.

**Punchline:**
"We don't test candidates. We verify them. Resume → Authenticity → Job-Skill → Live Proof. Every layer checks out, so you KNOW the candidate can deliver."

That's the core value."

---

## SECTION 7: Failure & Fallback Modes

### Q16: "What happens if Groq API is down? Or GitHub API rate-limits?"

**Your Answer (45 seconds):**

"We have fallbacks.

**If Groq is down:**
- Question generation fails → fallback to deterministic rule-based questions
- Example: "Extract identifiers from code and ask candidate if string X is a prefix."
- Always runnable; always evaluable.

**If GitHub API rate-limits:**
- PIIE analysis queued or cached
- Recruiter sees: 'Analysis in progress. Check back in 5 min.'
- Never blocks interview start.

**If Live Proof WebSocket fails:**
- Fall back to video-only or form submission
- Interview continues; just less smooth UX

**Philosophy:**
No single point of failure should kill an interview. We design for graceful degradation."

---

### Q17: "What's your plan if a candidate disputes their PIIE score or Live Proof result?"

**Your Answer (30 seconds):**

"Good question. Audit trail.

Every action is logged:
- PIIE: which GitHub API calls were made, what values returned
- Live Proof: video recording, code snapshots at each timestamp, test results
- Mock Prep: questions, answers, score calculation

If candidate disputes: recruiter has full transparency.

'Your PIIE score was 62 because: repo fork (0 pts), commits low (0 pts), skills matched (15 pts)...'

We can show exactly why. That defensibility is intentional."

---

## FINAL SUMMARY: Your Elevator Pitch

### Use This if You Have 60 Seconds

"SkillProof solves a real hiring problem: recruiters can't trust candidate claims.

We have three data layers:

1. **PIIE**: Auto-verify resume against actual GitHub (answers: 'Is the resume honest?')
2. **Scenario**: Generate job-specific challenges (answers: 'Can they do THIS job?')
3. **Live Proof**: Video + live coding + evaluation (answers: 'Can they deliver under observation?')

Each layer is deterministic, grounded, and auditable. No black-box AI scoring.

For recruiters, this cuts interview time in half while producing better hiring decisions.

For candidates, this proves their skills matter. They show their actual code, not solve abstract problems.

Not LeetCode + Zoom + LinkedIn. One platform. Integrated. Verifiable."

---

## Red Flags to Avoid (What NOT to Say)

❌ "PIIE automatically blocks low-score candidates"
✅ Instead: "PIIE flags for recruiter review. Recruiter decides."

❌ "AI evaluation is as trustworthy as humans"
✅ Instead: "AI is one data layer. Human judgment is final."

❌ "This eliminates bias in hiring"
✅ Instead: "This reduces subjective bias by providing structured data."

❌ "Every candidate must have GitHub"
✅ Instead: "PIIE works best with GitHub. For others, alternative modes available."

❌ "We can predict if a candidate will succeed at your company"
✅ Instead: "We verify they have the skills for the role. Success depends on culture fit, team dynamics, etc.—human decisions."

---

## Pre-Defense Preparation

**Rehearse These 3 Times:**
1. Q1 (AI circular evaluation)
2. Q7 (Why not LeetCode + Zoom)
3. Q15 (Core value / core problem)

**Know These Numbers Cold:**
- Time saved: ~50% (30 min → 15 min per interview)
- PIIE accuracy: detects forks, low activity, skill mismatches (real data)
- Groq latency: < 5 sec for question generation
- WebSocket latency: < 200ms for code sync
- Cost per interview: ~$1-2 (infrastructure)

**Have These Demos Ready:**
- /skill running smoothly (show existing features first)
- /skill2 Live Proof Mode working (code sync, test results, score)
- PIIE report showing breakdown with flags
- Mock Prep showing feedback on answers

---

**Good luck with your defense. You built something thoughtful. Show it with confidence.**

