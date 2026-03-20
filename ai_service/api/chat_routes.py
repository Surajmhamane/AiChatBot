from fastapi import APIRouter, HTTPException, Request
from fastapi.responses import JSONResponse
import time
import uuid

from models.chat_models import ChatRequest
from services.rag_service import answer_question
from utils.logger import logger

router = APIRouter(prefix="/api", tags=["Chat"])


@router.post("/chat")
async def chat(request: Request, payload: ChatRequest):

    # Generate correlation id for tracing
    correlation_id = str(uuid.uuid4())

    start_time = time.time()

    logger.info(
        f"[{correlation_id}] Chat request received | "
        f"document_id={payload.document_id} | "
        f"question={payload.question}"
    )

    try:

        # ---------------------------
        # Validation
        # ---------------------------

        if not payload.question or payload.question.strip() == "":
            raise HTTPException(
                status_code=400,
                detail="Question cannot be empty"
            )

        if payload.document_id is None:
            raise HTTPException(
                status_code=400,
                detail="Document ID is required"
            )

        # ---------------------------
        # Call RAG service
        # ---------------------------

        result = answer_question(
            question=payload.question,
            document_id=payload.document_id
        )

        execution_time = round(time.time() - start_time, 3)

        logger.info(
            f"[{correlation_id}] Chat response generated | "
            f"time={execution_time}s | "
            f"sources={len(result['sources'])}"
        )

        return JSONResponse(
            status_code=200,
            content={
                "success": True,
                "correlation_id": correlation_id,
                "data": {
                    "question": payload.question,
                    "answer": result["answer"],
                    "sources": result["sources"]
                },
                "execution_time_seconds": execution_time
            }
        )

    except HTTPException as http_error:

        logger.warning(
            f"[{correlation_id}] Validation error: {http_error.detail}"
        )

        raise http_error

    except Exception as e:

        logger.exception(
            f"[{correlation_id}] Unexpected error while processing chat"
        )

        raise HTTPException(
            status_code=500,
            detail="AI service failed to generate response"
        )   