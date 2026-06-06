# SkillProof /skill2 – Implementation Specification for Copilot

**Status:** Ready for development  
**Timeline:** 2 weeks (9 days of actual implementation)  
**Folder:** `/skill2` (copy of /skill, modifications only here)  
**Audience:** GitHub Copilot Chat prompts

---

## PREAMBLE: Before Starting

1. **DO NOT modify /skill.** It must remain demo-ready.
2. **Copy /skill to /skill2 first.**
   ```bash
   cp -r backend-core /skill2/backend-core
   cp -r backend-ai /skill2/backend-ai
   cp -r frontend /skill2/frontend
   ```
3. **Each prompt below is independent.** Complete one fully before moving to the next.
4. **Test each feature in isolation before integrating.**

---

## PROMPT 1: Role-Based Landing Page & Auth

### Prompt (Copy-Paste into Copilot)

```
I have a SkillProof project in /skill2 (copy of existing working codebase).
I need to add role-based landing page (Recruiter vs Candidate).

REQUIREMENTS:

Frontend (React):
1. Create new component: LandingPage.jsx at /skill2/frontend/src/app/page.tsx (replace existing home)
2. Display two large card buttons:
   - "I'm Hiring" → links to /recruiter/login
   - "I'm Looking for Work" → links to /candidate/login
3. Add styling to make cards prominent (use Framer Motion for entrance animation)

Backend (Spring Boot):
1. Add role field to JWT token: ROLE_RECRUITER or ROLE_CANDIDATE
2. Modify /api/auth/register endpoint to accept role parameter
3. Add role field to User model if not present
4. Update Auth config to check role for route protection

Backend (FastAPI) – if applicable:
1. No changes needed (FastAPI can read role from JWT)

Routing:
1. /recruiter/login → recruiter login page (if not present, create RecruiterAuth.jsx)
2. /candidate/login → candidate login page (if not present, create CandidateAuth.jsx)
3. /recruiter/dashboard → redirect here after recruiter login
4. /candidate/home → redirect here after candidate login

IMPORTANT:
- Keep all existing auth flows working
- Just add role routing on top
- Do not break existing /verify or /badge flows
- Use existing JWT implementation as base
```

### Expected Output
- ✅ LandingPage.jsx renders two cards
- ✅ Routes navigate to correct login pages
- ✅ JWT includes role field
- ✅ After login, redirects to role-specific dashboard
- ✅ Existing /skill flows still work

### Test
```bash
# Start all services
cd /skill2/frontend && npm run dev
cd /skill2/backend-core && mvn spring-boot:run
cd /skill2/backend-ai && uvicorn app.main:app --port 8000

# Navigate to http://localhost:3000
# Should see two cards
# Click each card, verify route
```

---

## PROMPT 2: Scenario Creation Page (Job-Based Context)

### Prompt (Copy-Paste into Copilot)

```
In /skill2, I need to create the Scenario Creation Page.
A Scenario is the unifying object for all challenges in a hiring flow.

REQUIREMENTS:

Data Model (Backend):
1. Create Scenario entity in Spring Boot:
   - id: UUID
   - recruiter_id: Long (foreign key to User)
   - job_title: String (e.g., "Senior Java Developer")
   - required_skills: List<String> (JSON stored as string)
   - experience_level: Enum (JUNIOR, MID, SENIOR)
   - data_source_mode: Enum (PUBLIC_REPO, SNIPPET, JOB_ONLY, SYNTHETIC)
   - data_source_value: String (URL or code or JD text)
   - generated_context: String (extracted code identifiers – pseudo-RAG)
   - expected_answers: String (JSON mapping question_id → keywords/concepts)
   - status: Enum (DRAFT, ACTIVE, CLOSED)
   - created_at: LocalDateTime
   
2. Create ScenarioRepository extending JpaRepository<Scenario, UUID>
   - findByRecruiterId(Long recruiterId)

3. Create ScenarioService with method:
   - createScenario(ScenarioRequest): Scenario
   
4. Create /api/recruiter/scenario/create endpoint (POST)
   - Input: { job_title, required_skills[], experience_level, data_source_mode, data_source_value }
   - Output: { scenario_id, status: "CREATED" }
   - Auth: ROLE_RECRUITER only

Frontend (React):
1. Create CreateScenario.jsx component at /skill2/frontend/src/app/recruiter/scenario/new.tsx
2. 5-step wizard:
   
   Step 1: Job Details
   ├─ Input: Job Title (text)
   ├─ Input: Required Skills (multi-select, suggestions: Java, Spring Boot, PostgreSQL, etc.)
   ├─ Radio: Experience Level (JUNIOR / MID / SENIOR)
   └─ Next button
   
   Step 2: Choose Data Source Mode
   ├─ Card 1: "Public GitHub Repo" (icon: GitHub logo)
   ├─ Card 2: "Code Snippet" (icon: code brackets)
   ├─ Card 3: "Job Description Only" (icon: document)
   ├─ Card 4: "Synthetic Simulation" (icon: AI sparkle)
   └─ Back / Next buttons
   
   Step 3: Input Based on Mode
   ├─ If PUBLIC_REPO: [GitHub URL input] (validate format)
   ├─ If SNIPPET: [Code textarea, 500 char min]
   ├─ If JOB_ONLY: [Additional JD details textarea]
   ├─ If SYNTHETIC: [Show preview; "Generate Code" button]
   └─ Back / Next buttons
   
   Step 4: Preview Generated Context
   ├─ Show: "Extracted Identifiers: OrderService, processOrder(), @Transactional, ..."
   ├─ Show: "Sample Questions: [Q1 preview], [Q2 preview], ..."
   ├─ Show: "Test Cases: Case 1 input/output, Case 2, ..."
   └─ Back / Next buttons
   
   Step 5: Review & Publish
   ├─ Display all settings as summary cards
   ├─ Show: "This will create: 5 interview questions + 1 coding challenge + 1 PR review + 2 live tasks"
   ├─ Button: "Publish Scenario" (POST to backend)
   ├─ On success: Show "Scenario created! Invite link: [copy-able link]"
   └─ Back button

3. Styling:
   - Use Tailwind for layout
   - Progress bar at top showing current step
   - Card-based UI for mode selection (Framer Motion hover effects)

IMPORTANT:
- All input validation on frontend before sending
- Each step should be independently saved as draft (optional)
- Do NOT break existing challenge creation flow
```

### Expected Output
- ✅ CreateScenario.jsx renders 5-step wizard
- ✅ Step 2 shows 4 mode cards
- ✅ Form validates input
- ✅ POST /api/recruiter/scenario/create succeeds
- ✅ Scenario persisted to database
- ✅ Invite link generated

### Test
```bash
curl -X POST http://localhost:8080/api/recruiter/scenario/create \
  -H "Authorization: Bearer {recruiter_jwt}" \
  -H "Content-Type: application/json" \
  -d '{
    "job_title": "Senior Backend Engineer",
    "required_skills": ["Java", "Spring Boot"],
    "experience_level": "SENIOR",
    "data_source_mode": "PUBLIC_REPO",
    "data_source_value": "https://github.com/user/repo"
  }'
```

---

## PROMPT 3: Pre-Interview Intelligence Engine (PIIE)

### Prompt (Copy-Paste into Copilot)

```
In /skill2, create PIIE (Pre-Interview Intelligence Engine).
This is the GitHub + Resume verification system.

REQUIREMENTS:

Backend (FastAPI):
1. Add new endpoint: POST /api/piie/analyze
   - Input: { candidate_id, job_id, github_username (optional), resume_text }
   - Process:
     a) Fetch GitHub user profile (GitHub REST API, use GITHUB_TOKEN env var for rate limit)
     b) Scan resume_text for skill keywords (regex: extract skill names)
     c) Run 7 checks (see below)
     d) Aggregate scores
     e) Return breakdown
   
2. Seven checks (each can be 0-10, 0-25, 0-20, etc.):
   
   CHECK 1: GitHub Account Linked (10 pts max)
     - Input: github_username
     - GitHub API: GET /users/{username}
     - If 200: +10 pts, status: "PASS", reason: "Account found"
     - If 404: 0 pts, status: "FAIL", reason: "GitHub not found"
   
   CHECK 2: Resume Skills vs JD (25 pts max)
     - Extract skills from resume_text (simple keyword list: Java, Spring, Python, etc.)
     - Compare vs job_required_skills from Scenario
     - Score: (matched_skills / required_skills) * 25
     - Example: Requires [Java, Spring Boot, SQL], Resume has [Java, Spring Boot] → 2/3 * 25 = 16 pts
   
   CHECK 3: Project in GitHub (20 pts max)
     - Extract project names from resume_text
     - For each project, call GitHub API: GET /repos/{username}/{project_name}
     - If found and not archived: +20 pts (first project), partial if more
     - If not found: 0 pts, flag: "Project XYZ not found"
   
   CHECK 4: Not a Fork (10 pts max)
     - For each repo found, check GitHub API fork field
     - If fork == false: +10 pts
     - If fork == true: 0 pts, flag: "Forked repo"
   
   CHECK 5: Primary Language Matches (15 pts max)
     - GitHub API: GET /repos/{username}/{repo}/languages
     - Returns: {"Java": 45000, "Python": 3000, ...}
     - Calculate percentage: Java = 45000 / (45000+3000) * 100 = 94%
     - Compare against required_skills
     - If primary language in required_skills and > 40%: +15 pts
     - If partial match: partial credit
   
   CHECK 6: Recent Commit Activity (10 pts max)
     - GitHub API: GET /repos/{username}/{repo}/commits?since={90_days_ago}
     - Count commits in last 90 days
     - If > 10: +10 pts
     - If 1-10: +5 pts
     - If 0: 0 pts, flag: "No recent activity"
   
   CHECK 7: PR / Issue Participation (10 pts max)
     - GitHub API: Check if repos have open/closed PRs authored by username
     - If any PRs: +10 pts (shows collaboration)
     - If no PRs: 0 pts
   
3. Output structure:
   {
     "total_score": 78,
     "max_score": 100,
     "breakdown": [
       {
         "check": "GitHub Linked",
         "score": 10,
         "max": 10,
         "status": "PASS",
         "reason": "Account found"
       },
       {
         "check": "Skills Match",
         "score": 20,
         "max": 25,
         "status": "PARTIAL",
         "reason": "Matched 4/5 required skills"
       },
       ...
     ],
     "flags": [
       "Forked repo: project-abc",
       "Low activity: 3 commits in 90 days"
     ],
     "recommendation": "PROCEED" | "REVIEW" | "LOW_MATCH"
   }

4. Recommendation logic:
   - score >= 75: "PROCEED"
   - score 50-74: "REVIEW"
   - score < 50: "LOW_MATCH"

Frontend (React):
1. Create PIIEReport.jsx component
2. Display:
   - Large score badge (animated counter: 0 → final_score)
   - Breakdown table: Check name | Score | Max | Status | Reason
   - Color coding: Green (PASS), Amber (PARTIAL), Red (FAIL)
   - Flags section (red badges): "Forked repo", "Low activity"
   - Recommendation bar (green/amber/red)

3. Create recruiter dashboard: /recruiter/candidates/{jobId}
   - List candidates who applied
   - Show PIIE score for each (sorted highest first)
   - Action buttons: [Proceed to Interview] [Needs Review] [Skip]
   - Clicking Proceed → create live session invite for candidate

IMPORTANT:
- GitHub API calls must use GITHUB_TOKEN env var (rate limit: 60/hr without token, 5000/hr with)
- Handle GitHub API errors gracefully (rate limit, repo not found, etc.)
- Cache results (PIIE score shouldn't change within 24 hours)
- Do NOT block candidates; PIIE is recruiter-facing data only
```

### Expected Output
- ✅ POST /api/piie/analyze returns breakdown
- ✅ Score calculated correctly (0-100)
- ✅ Breakdown shows all 7 checks
- ✅ Flags populated
- ✅ Recommendation logic works
- ✅ Frontend displays report with colors

### Test
```bash
curl -X POST http://localhost:8000/api/piie/analyze \
  -H "Content-Type: application/json" \
  -d '{
    "candidate_id": 123,
    "job_id": 456,
    "github_username": "octocat",
    "resume_text": "Experienced in Java, Spring Boot, PostgreSQL. Built OrderService API, PaymentGateway. 5 years backend."
  }'
```

---

## PROMPT 4: Mock Interview Prep (Candidate Self-Practice)

### Prompt (Copy-Paste into Copilot)

```
In /skill2, create Mock Interview Prep for candidates.
Candidates select their own GitHub repo and answer questions generated from their code.

REQUIREMENTS:

Backend (FastAPI):
1. New endpoint: POST /api/mock/start
   - Input: { candidate_id, github_repo_url, mode: "QUICK" | "FULL" }
   - Process:
     a) Fetch repo file list from GitHub API
     b) Filter: exclude test files, node_modules, .git, binary files
     c) Pick largest Java/Python/JS source file
     d) Extract class names, method signatures (using regex or simple parser)
     e) Call existing Groq LLM question generator with these identifiers
     f) Generate 5 questions, each with expected_keywords stored in DB
     g) Create MockPrepSession record
   - Output: { session_id, questions: [ { question_id, question_text, file_reference } ] }
   
2. New endpoint: POST /api/mock/submit-answer
   - Input: { session_id, question_id, answer_text }
   - Process:
     a) Fetch question and expected_keywords from DB
     b) Tokenize answer_text (simple word split)
     c) Calculate match: (keywords_found_in_answer / total_expected_keywords) * 100
     d) Generate one-line feedback
     e) Store submission result
   - Output: { score, matched_keywords: [keyword1, keyword2], missed_keywords: [...], feedback }
   
3. New endpoint: GET /api/mock/{sessionId}/report
   - Output: {
       session_id,
       repo_url,
       mode,
       created_at,
       questions_answered: 5,
       average_score: 82,
       strong_areas: ["Transactions", "Spring patterns"],
       weak_areas: ["Security", "Testing"],
       ready_for_interview: true,
       recommendations: ["Study JWT auth", "Add test coverage"]
     }

Frontend (React):
1. Create MockPrepSession.jsx component at /candidate/mock-prep
   - Step 1: Connect GitHub
     ├─ Button: "Connect GitHub" (OAuth, if not already connected)
     ├─ Show: "Repos found: [dropdown of candidate's repos]"
     └─ Next
   
   - Step 2: Choose Mode
     ├─ Radio: "Quick Practice (5 Qs, no timer)"
     ├─ Radio: "Full Mock (timed, with follow-ups)"
     └─ Next
   
   - Step 3: Confirm Repo
     ├─ Show: "Selected repo: [repo_name]"
     ├─ Show: "This will generate 5 questions from your code"
     ├─ Button: "Start Practice"
     └─ POST /api/mock/start → show questions

2. Create MockPrepQuestion.jsx component
   - Display current question number (1/5)
   - Show question_text
   - Show file_reference (path to source file)
   - Textarea for answer (minimum 20 chars)
   - Button: "Submit Answer"
   - On submit:
     ├─ Show score (animated: 0 → final)
     ├─ Show matched_keywords (green chips)
     ├─ Show missed_keywords (grey chips)
     ├─ Show feedback line
     ├─ Button: "Next Question" or "View Report" (if last Q)

3. Create MockPrepReport.jsx component
   - Display summary:
     ├─ Average score (large, colored)
     ├─ Question breakdown (Q1: 85%, Q2: 92%, etc.)
     ├─ Strong areas (skills where avg score > 85)
     ├─ Weak areas (skills where avg score < 70)
     ├─ "Ready for Interview: YES/NO" banner
     ├─ Recommendations (bulleted list)
     └─ Button: "Download Report" (optional)

IMPORTANT:
- Do NOT show correct answers (this is practice, not a test)
- Do NOT time Quick mode; time Full mode (e.g., 10 min total)
- Store all mock sessions in DB (candidate can retake later)
- Reuse existing Groq question generation (don't create new pipeline)
```

### Expected Output
- ✅ POST /api/mock/start fetches repo, generates 5 questions
- ✅ Questions have expected_keywords stored
- ✅ POST /api/mock/submit-answer calculates score correctly
- ✅ MockPrepSession.jsx renders 3-step flow
- ✅ Score calculated for each answer
- ✅ Report shows summary

### Test
```bash
curl -X POST http://localhost:8000/api/mock/start \
  -H "Content-Type: application/json" \
  -d '{
    "candidate_id": 123,
    "github_repo_url": "https://github.com/user/MyAPI",
    "mode": "FULL"
  }'
```

---

## PROMPT 5: Live Proof Mode (Video + Code + Real-Time Score)

### Prompt (Copy-Paste into Copilot)

```
In /skill2, enhance Live Session to include Monaco Editor + WebSocket + real-time score.
This is the killer feature: video + code + test results on ONE screen.

REQUIREMENTS:

Backend (FastAPI):
1. New WebSocket endpoint: ws://localhost:8000/ws/live/{room_id}
   - Accepts connections from candidate and recruiter
   - Broadcasts code_update events in real-time
   - Sends test_result when candidate clicks Run
   - Sends speech_text when candidate speaks

2. WebSocket Event Types:
   
   EVENT: code_update (candidate → server → recruiter)
   {
     "type": "code_update",
     "room_id": "...",
     "code": "public class OrderService { ... }",
     "candidate_id": 123,
     "timestamp": 1234567890
   }
   Server broadcasts to recruiter view.
   
   EVENT: run_code (candidate → server)
   {
     "type": "run_code",
     "room_id": "...",
     "code": "...",
     "language": "java"
   }
   Server:
     a) Call existing code execution service
     b) Capture test results
     c) Broadcast as test_result event
   
   EVENT: test_result (server → recruiter)
   {
     "type": "test_result",
     "passed": 3,
     "total": 4,
     "score": 75,
     "feedback": "N+1 query in test 4"
   }
   
   EVENT: speech_text (candidate → server → recruiter)
   {
     "type": "speech_text",
     "transcript": "I use @Transactional for atomicity",
     "matched_concepts": ["@Transactional", "atomicity"],
     "concept_score": 85
   }

3. Use python-websockets library for FastAPI
4. Add CORS for WebSocket separately from REST CORS

Frontend (React):
1. Create LiveProofRoom.jsx component
   - Split layout (40% left, 60% right using CSS Grid)
   
   LEFT PANEL (40%):
   ├─ Jitsi iframe (existing room ID logic)
   │  └─ <iframe src={`https://meet.jit.si/${roomId}`} allow="camera; microphone" />
   ├─ Current question text (from Scenario)
   ├─ Speech transcript (live scrolling textarea, read-only)
   ├─ Concept matches display (green chips for matched, grey for unmatched)
   
   RIGHT PANEL (60%):
   ├─ Monaco Editor (npm install @monaco-editor/react)
   │  ├─ Read-only for recruiter
   │  ├─ Editable for candidate
   │  ├─ Language based on challenge
   ├─ Run button (candidate) or label (recruiter: "Monitoring...")
   ├─ Output console (test results)
   ├─ Score bar at top:
   │  ├─ "Tests: 3/4 PASS (75%)" (animated update)
   │  ├─ "Concept Score: 82%" (from speech)
   │  └─ Overall progress bar

2. WebSocket Integration (React):
   ```jsx
   import { useEffect, useRef, useState } from 'react';
   
   export default function LiveProofRoom({ roomId, role }) {
     const ws = useRef(null);
     const [code, setCode] = useState('');
     const [testResult, setTestResult] = useState(null);
     const [transcript, setTranscript] = useState('');
     
     useEffect(() => {
       ws.current = new WebSocket(`ws://localhost:8000/ws/live/${roomId}`);
       
       ws.current.onmessage = (e) => {
         const event = JSON.parse(e.data);
         
         if (event.type === 'code_update') {
           setCode(event.code); // Recruiter sees live code
         }
         if (event.type === 'test_result') {
           setTestResult(event); // Both see score
         }
         if (event.type === 'speech_text') {
           setTranscript(event.transcript);
           // Display matched_concepts
         }
       };
       
       return () => ws.current.close();
     }, [roomId]);
     
     const handleCodeChange = (newCode) => {
       setCode(newCode);
       if (role === 'CANDIDATE') {
         ws.current.send(JSON.stringify({
           type: 'code_update',
           code: newCode,
           room_id: roomId
         }));
       }
     };
     
     const handleRunCode = () => {
       ws.current.send(JSON.stringify({
         type: 'run_code',
         code: code,
         language: 'java' // or from scenario
       }));
     };
     
     return (
       <div className="flex h-screen gap-4 p-4 bg-dark">
         {/* LEFT: Video + Question + Transcript */}
         <div className="w-2/5 space-y-4">
           <iframe
             src={`https://meet.jit.si/${roomId}`}
             className="w-full h-64 rounded border"
             allow="camera; microphone"
           />
           <div className="bg-card p-4 rounded">
             <p className="text-sm text-gray">Current Question</p>
             <p className="text-base font-medium">{/* question from scenario */}</p>
           </div>
           <div className="bg-card p-4 rounded h-32 overflow-auto">
             <p className="text-sm text-gray">Speech Transcript (Live)</p>
             <p className="text-sm">{transcript}</p>
           </div>
         </div>
         
         {/* RIGHT: Editor + Score + Output */}
         <div className="w-3/5 space-y-4">
           {/* Score Bar */}
           <div className="bg-card p-3 rounded flex items-center gap-4">
             <div>Tests: {testResult?.passed}/{testResult?.total} PASS</div>
             <div className="flex-1 bg-gray-700 h-2 rounded overflow-hidden">
               <div
                 className="bg-green h-full transition-all"
                 style={{ width: `${testResult ? (testResult.passed / testResult.total) * 100 : 0}%` }}
               />
             </div>
             <div className="text-lg font-bold">{testResult?.score || 0}%</div>
           </div>
           
           {/* Monaco Editor */}
           <div className="flex-1 bg-card rounded overflow-hidden border border-gray-600">
             <Editor
               height="100%"
               language="java"
               value={code}
               onChange={handleCodeChange}
               readOnly={role === 'RECRUITER'}
               theme="vs-dark"
               options={{
                 minimap: { enabled: false },
                 fontSize: 14,
                 lineNumbers: true
               }}
             />
           </div>
           
           {/* Action Buttons + Output */}
           {role === 'CANDIDATE' && (
             <button
               onClick={handleRunCode}
               className="px-6 py-2 bg-blue rounded text-white font-semibold"
             >
               Run Code
             </button>
           )}
           
           <div className="bg-card p-3 rounded text-xs font-mono max-h-24 overflow-auto">
             {testResult?.feedback}
           </div>
         </div>
       </div>
     );
   }
   ```

3. Speech-to-Text (Web Speech API, no backend):
   - Use window.webkitSpeechRecognition
   - Candidate enables mic
   - Transcript updates live
   - Compare against scenario.expected_concepts
   - Send via WebSocket as speech_text event

IMPORTANT:
- Monaco + Jitsi + WebSocket is complex. Do this LAST after others stabilize.
- Test WebSocket with a simple echo first, then add game logic.
- Jitsi iframe CORS: add allow="camera; microphone" attribute.
- Code sync is ONE-WAY: candidate edits, recruiter receives (not bidirectional).
```

### Expected Output
- ✅ WebSocket connects
- ✅ Code updates broadcast in real-time
- ✅ Test results sent and displayed
- ✅ Score bar updates animated
- ✅ Speech transcript appears live
- ✅ Jitsi iframe loads without CORS errors

### Test
```
1. Open recruiter view: http://localhost:3000/live/abc123?role=recruiter
2. Open candidate view: http://localhost:3000/live/abc123?role=candidate
3. Candidate types code → recruiter sees it live
4. Candidate clicks Run → test results appear for both
```

---

## PROMPT 6: Speech-to-Text Integration (Browser Web Speech API)

### Prompt (Copy-Paste into Copilot)

```
In /skill2, add speech-to-text to Live Proof Mode.
Use browser Web Speech API (no backend needed, no cost).

REQUIREMENTS:

Frontend (React) – Add to LiveProofRoom.jsx:

1. Create SpeechRecognition hook:
   ```jsx
   import { useEffect, useState } from 'react';
   
   export function useSpeechRecognition() {
     const [transcript, setTranscript] = useState('');
     const [isListening, setIsListening] = useState(false);
     
     useEffect(() => {
       const SpeechRecognition = window.SpeechRecognition || window.webkitSpeechRecognition;
       if (!SpeechRecognition) return; // Fallback if not supported
       
       const recognition = new SpeechRecognition();
       recognition.continuous = true;
       recognition.interimResults = true;
       
       recognition.onstart = () => setIsListening(true);
       recognition.onend = () => setIsListening(false);
       
       recognition.onresult = (e) => {
         let interimTranscript = '';
         for (let i = e.resultIndex; i < e.results.length; i++) {
           const transcript = e.results[i][0].transcript;
           if (e.results[i].isFinal) {
             setTranscript(prev => prev + ' ' + transcript);
           } else {
             interimTranscript += transcript;
           }
         }
       };
       
       return () => recognition.stop();
     }, []);
     
     return { transcript, isListening, setTranscript };
   }
   ```

2. In LiveProofRoom.jsx LEFT PANEL, add:
   ```jsx
   const { transcript, isListening } = useSpeechRecognition();
   
   {/* Speech Controls */}
   <div className="bg-card p-4 rounded">
     <button
       onClick={() => setShowSpeech(!showSpeech)}
       className={`px-4 py-2 rounded ${isListening ? 'bg-red' : 'bg-blue'}`}
     >
       {isListening ? '🎤 Stop Explaining' : '🎤 Start Explaining'}
     </button>
   </div>
   
   {/* Transcript Display */}
   <div className="bg-card p-4 rounded h-32 overflow-auto">
     <p className="text-sm text-gray">Speech Transcript (Live)</p>
     <p className="text-sm">{transcript}</p>
   </div>
   
   {/* Concept Matches */}
   <div className="bg-card p-4 rounded">
     <p className="text-sm text-gray">Concepts Detected</p>
     <div className="flex gap-2 flex-wrap mt-2">
       {matchedConcepts.map(concept => (
         <span key={concept} className="px-3 py-1 bg-green-600 text-white text-xs rounded">
           ✓ {concept}
         </span>
       ))}
       {unmatchedConcepts.map(concept => (
         <span key={concept} className="px-3 py-1 bg-gray-600 text-white text-xs rounded">
           ○ {concept}
         </span>
       ))}
     </div>
   </div>
   ```

3. Send transcript via WebSocket:
   ```jsx
   useEffect(() => {
     if (transcript && ws.current) {
       const matched = scenario.expected_concepts.filter(c =>
         transcript.toLowerCase().includes(c.toLowerCase())
       );
       ws.current.send(JSON.stringify({
         type: 'speech_text',
         transcript,
         matched_concepts: matched,
         concept_score: (matched.length / scenario.expected_concepts.length) * 100
       }));
     }
   }, [transcript]);
   ```

IMPORTANT:
- Web Speech API only works on Chrome, Edge, Safari (not Firefox)
- Fallback: show message "Speech recognition not supported in your browser"
- It's a bonus signal, not a gate
- Do NOT block interview if speech fails
- Add browser compatibility check:
  ```jsx
  const SpeechRecognition = window.SpeechRecognition || window.webkitSpeechRecognition;
  if (!SpeechRecognition) {
    // Show fallback UI
  }
  ```
```

### Expected Output
- ✅ Microphone button toggles
- ✅ Transcript appears in real-time
- ✅ Matched concepts show as green chips
- ✅ Unmatched concepts show as grey chips
- ✅ Works on Chrome/Edge/Safari
- ✅ Graceful fallback on unsupported browsers

---

## CHECKLIST: Before Demo (2-Week Sprint)

### Week 1: Implementation
- [ ] Prompt 1: Landing Page (1 day)
- [ ] Prompt 2: Scenario Creation (2 days)
- [ ] Prompt 3: PIIE Analysis (2 days)
- [ ] Prompt 4: Mock Interview Prep (2 days)
- **Total: 7 days**

### Week 2: Polish + Live Feature
- [ ] Prompt 5: Live Proof Mode (3 days)
- [ ] Prompt 6: Speech-to-Text (4 hours, can be done in parallel)
- [ ] Testing all features end-to-end (1 day)
- [ ] Bug fixes + UX polish (1 day)
- **Total: 2 days buffer**

### Pre-Demo Validation Checklist
- [ ] /skill folder untouched and demo-ready
- [ ] /skill2 all 6 prompts completed
- [ ] Each feature tested in isolation
- [ ] Integration tested end-to-end
- [ ] No console errors in browser DevTools
- [ ] Backend logs clean (no exceptions)
- [ ] PIIE scores populate correctly
- [ ] Live session WebSocket connects
- [ ] Mock prep generates questions
- [ ] Scenario creation stores in DB
- [ ] JWT role-based routing works

---

## DEMO SCRIPT (5-7 Minutes)

```
SLIDE 1: Show /skill (current) briefly
"This is the working SkillProof. Fully functional. 5 questions, 2 challenges, live sessions.
But the invigilator asked: How do you validate random AI questions? How is this different from LeetCode + Zoom?
That's what /skill2 addresses."

SLIDE 2: Open /skill2 at root
"Now meet /skill2. Same codebase, new features."

DEMO 1: Landing Page (30 sec)
"Recruiter or Candidate? First split the experience."
→ Click Recruiter → shows recruiter dashboard

DEMO 2: Scenario Creation (60 sec)
"Recruiter creates a job scenario. Not random—job-specific."
→ Click "New Scenario" → fill job details → pick GitHub repo mode → show generated context

DEMO 3: PIIE (60 sec)
"A candidate applies. PIIE instantly verifies their resume."
→ Show PIIE report: Score 78/100. Flags resume claims. Shows breakdown.

DEMO 4: Mock Prep (60 sec)
"Candidate practices first. Uses their own GitHub project."
→ Start mock session → candidate answers questions from their code → shows report

DEMO 5: Live Proof Mode (120 sec)
"Live interview. Video + code + score in one screen."
→ Open recruiter + candidate links in two browsers
→ Candidate types code → recruiter sees it live
→ Candidate clicks Run → test results appear
→ Candidate speaks → speech appears on recruiter screen

FINAL: "This is not LeetCode + Zoom. This is one platform where everything is grounded in the job,
verified before interview, and evaluated with ground truth. We don't test candidates. We verify them."
```

---

## TECHNICAL STACK SUMMARY

| Component | Technology | Why |
|-----------|-----------|-----|
| Frontend | React 18 + TypeScript | Existing; keep as-is |
| Frontend Editor | Monaco (@monaco-editor/react) | LeetCode-grade experience |
| Frontend Video | Jitsi Meet iframe | Free, embedded, no keys |
| Backend Core | Spring Boot (existing) | Scenario + auth + role |
| Backend AI | FastAPI (existing) | WebSocket + LLM |
| Database | MySQL (existing) | Scenario + PIIE cache |
| GitHub API | REST API (no GraphQL) | Simpler; 5000 req/hr with token |
| Speech API | Web Speech API | Browser native; no backend |
| WebSocket | FastAPI + python-websockets | Real-time code sync |

---

## COMMON MISTAKES TO AVOID

1. ❌ Modifying /skill. Always modify /skill2.
2. ❌ Blocking candidates on PIIE score. It's informational only.
3. ❌ Storing expected answers at evaluation time instead of generation time. Lock them upfront.
4. ❌ Not handling GitHub API rate limits. Use GITHUB_TOKEN env var.
5. ❌ Jitsi iframe without allow="camera; microphone". CORS will block.
6. ❌ WebSocket without proper CORS. Add separately from REST CORS.
7. ❌ Assuming Web Speech API works everywhere. Add browser detection.
8. ❌ Mock prep feedback revealing correct answers. Keep it vague and helpful.

---

**End of Implementation Specification. Ready for Copilot.**

