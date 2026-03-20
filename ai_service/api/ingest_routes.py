from fastapi import APIRouter, UploadFile, File, BackgroundTasks, HTTPException, Request
from fastapi.responses import JSONResponse

from services.ingestion_service import ingest_document
from config.settings import settings
from utils.logger import logger

import shutil
import os
import uuid
import time
from pathlib import Path


router = APIRouter(prefix="/api", tags=["Document Ingestion"])


UPLOAD_DIR = settings.UPLOAD_DIR
os.makedirs(UPLOAD_DIR, exist_ok=True)


ALLOWED_FILE_TYPES = [".pdf"]
MAX_FILE_SIZE_MB = 20


@router.post("/ingest")
async def ingest(
    request: Request,
    document_id: int,
    background_tasks: BackgroundTasks,
    file: UploadFile = File(...)
):

    correlation_id = str(uuid.uuid4())
    start_time = time.time()

    logger.info(f"[{correlation_id}] Ingestion request received | document_id={document_id}")

    try:

        # ------------------------------
        # Validate file extension
        # ------------------------------

        file_extension = Path(file.filename).suffix.lower()

        if file_extension not in ALLOWED_FILE_TYPES:
            raise HTTPException(
                status_code=400,
                detail=f"Invalid file type. Allowed: {ALLOWED_FILE_TYPES}"
            )

        # ------------------------------
        # Validate file size
        # ------------------------------

        contents = await file.read()

        file_size_mb = len(contents) / (1024 * 1024)

        if file_size_mb > MAX_FILE_SIZE_MB:
            raise HTTPException(
                status_code=400,
                detail=f"File too large. Max size is {MAX_FILE_SIZE_MB} MB"
            )

        # Reset file pointer
        file.file.seek(0)

        # ------------------------------
        # Generate unique file name
        # ------------------------------

        unique_filename = f"{uuid.uuid4()}_{file.filename}"
        file_path = os.path.join(UPLOAD_DIR, unique_filename)

        # ------------------------------
        # Save file securely
        # ------------------------------

        with open(file_path, "wb") as buffer:
            shutil.copyfileobj(file.file, buffer)

        logger.info(
            f"[{correlation_id}] File saved | document_id={document_id} | path={file_path}"
        )

        # ------------------------------
        # Background ingestion
        # ------------------------------

        background_tasks.add_task(
            ingest_document,
            file_path,
            document_id
        )

        execution_time = round(time.time() - start_time, 3)

        logger.info(
            f"[{correlation_id}] Background ingestion started | time={execution_time}s"
        )

        return JSONResponse(
            status_code=200,
            content={
                "success": True,
                "correlation_id": correlation_id,
                "message": "Document uploaded successfully. Processing started.",
                "data": {
                    "document_id": document_id,
                    "filename": unique_filename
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
            f"[{correlation_id}] Unexpected error during ingestion"
        )

        raise HTTPException(
            status_code=500,
            detail="Failed to process document upload"
        )