import logging
from fastapi import APIRouter, HTTPException
from groq import Groq
import os

router = APIRouter()
logger = logging.getLogger(__name__)


class GenerateClaimQuestionRequest:
    """Request model for claim question generation"""
    def __init__(self, claim_text: str, skills: str):
        self.claim_text = claim_text
        self.skills = skills


class GenerateClaimQuestionResponse:
    """Response model for claim question generation"""
    def __init__(self, question: str, status: str = "success"):
        self.question = question
        self.status = status


class AssessEvidenceStrengthRequest:
    """Request model for evidence strength assessment"""
    def __init__(self, claim_text: str, answer_text: str):
        self.claim_text = claim_text
        self.answer_text = answer_text


class AssessEvidenceStrengthResponse:
    """Response model for evidence strength assessment"""
    def __init__(self, strength: str, justification: str, status: str = "success"):
        self.strength = strength
        self.justification = justification
        self.status = status


@router.post("/generate-claim-question")
async def generate_claim_question(request: dict):
    """
    Generate a specific technical interview question based on a resume claim.
    
    Input:
    {
        "claim_text": "Built a payment gateway using Spring Boot and RabbitMQ",
        "skills": "Java, Spring Boot, RabbitMQ"
    }
    
    Output:
    {
        "question": "...",
        "status": "success"
    }
    """
    
    claim_text = request.get("claim_text", "")
    skills = request.get("skills", "")
    
    if not claim_text or not claim_text.strip():
        raise HTTPException(status_code=400, detail="claim_text is required")
    
    logger.info(f"Generating claim question for: {claim_text[:50]}...")
    
    try:
        groq_key = os.getenv("GROQ_API_KEY")
        if not groq_key:
            logger.error("GROQ_API_KEY not set")
            raise HTTPException(status_code=500, detail="AI service not configured")
        
        groq_client = Groq(api_key=groq_key)
        
        prompt = f"""You are an expert technical interviewer. A candidate claims: "{claim_text}"

Their known technical skills: {skills}

Generate ONE specific, technical interview question that would reliably verify whether the candidate actually performed this claim. The question should:
1. Probe implementation details and design choices related to the claim
2. Be answerable only by someone who has actually done this work
3. Not be generic - it should be specific to the claim
4. Be concise but comprehensive
5. Not require code snippets - just conceptual understanding

Return ONLY the question text, nothing else. Do not include "Question:" or any preamble."""

        response = groq_client.chat.completions.create(
            model="llama-3.1-8b-instant",
            messages=[
                {
                    "role": "user",
                    "content": prompt
                }
            ],
            max_tokens=300,
            temperature=0.7
        )
        
        question = response.choices[0].message.content.strip()
        
        if not question or len(question) < 10:
            logger.warning("Generated question is too short, using fallback")
            question = f"Explain how you would implement: {claim_text}. What specific challenges did you face?"
        
        logger.info("Successfully generated claim question")
        
        return {
            "question": question,
            "status": "success"
        }
    
    except HTTPException:
        raise
    except Exception as e:
        logger.error(f"Error generating claim question: {e}")
        raise HTTPException(status_code=500, detail=f"Failed to generate question: {str(e)}")


@router.post("/assess-evidence-strength")
async def assess_evidence_strength(request: dict):
    """
    Assess the evidence strength of a candidate's answer relative to their claim.
    
    Input:
    {
        "claim_text": "Built a payment gateway using Spring Boot and RabbitMQ",
        "answer_text": "We used Spring Boot with RabbitMQ for async processing..."
    }
    
    Output:
    {
        "strength": "HIGH" | "MEDIUM" | "LOW",
        "justification": "...",
        "status": "success"
    }
    """
    
    claim_text = request.get("claim_text", "")
    answer_text = request.get("answer_text", "")
    
    if not claim_text or not answer_text:
        raise HTTPException(status_code=400, detail="claim_text and answer_text are required")
    
    logger.info("Assessing evidence strength for claim verification")
    
    try:
        groq_key = os.getenv("GROQ_API_KEY")
        if not groq_key:
            logger.error("GROQ_API_KEY not set")
            raise HTTPException(status_code=500, detail="AI service not configured")
        
        groq_client = Groq(api_key=groq_key)
        
        prompt = f"""You are an expert technical interviewer evaluating a candidate's claim.

Claim: "{claim_text}"
Candidate's Answer: "{answer_text}"

Based on the answer provided, assess how strongly it supports the candidate's claim. Consider:
1. Specific technical details mentioned
2. Evidence of hands-on experience
3. Accuracy of technical concepts
4. Depth of understanding demonstrated

Respond with ONLY a JSON object (no markdown, no explanation):
{{"strength": "HIGH|MEDIUM|LOW", "justification": "one sentence explaining your assessment"}}

HIGH = Strong evidence the candidate has done this work
MEDIUM = Some evidence but with gaps or generalization
LOW = Weak evidence or generic answer that could apply to anyone"""

        response = groq_client.chat.completions.create(
            model="llama-3.1-8b-instant",
            messages=[
                {
                    "role": "user",
                    "content": prompt
                }
            ],
            max_tokens=200,
            temperature=0.5
        )
        
        response_text = response.choices[0].message.content.strip()
        
        # Parse JSON response
        import json
        try:
            result = json.loads(response_text)
            strength = result.get("strength", "MEDIUM")
            justification = result.get("justification", "Assessment completed")
        except json.JSONDecodeError:
            logger.warning(f"Could not parse JSON response: {response_text}")
            strength = "MEDIUM"
            justification = "Assessment completed"
        
        # Validate strength value
        if strength not in ["HIGH", "MEDIUM", "LOW"]:
            strength = "MEDIUM"
        
        logger.info(f"Evidence strength assessed: {strength}")
        
        return {
            "strength": strength,
            "justification": justification,
            "status": "success"
        }
    
    except HTTPException:
        raise
    except Exception as e:
        logger.error(f"Error assessing evidence strength: {e}")
        raise HTTPException(status_code=500, detail=f"Failed to assess evidence: {str(e)}")
