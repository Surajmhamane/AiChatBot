from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware
from dotenv import load_dotenv
import os

from config.settings import settings
from utils.logger import logger

from api.chat_routes import router as chat_router
from api.ingest_routes import router as ingest_router


# -----------------------------------------
# Load environment variables
# -----------------------------------------

load_dotenv()

os.environ["OPENAI_API_KEY"] = settings.OPENAI_API_KEY


# -----------------------------------------
# Create FastAPI app
# -----------------------------------------

app = FastAPI(
    title=settings.APP_NAME,
    description="Enterprise AI RAG Service for Document Chat",
    version="1.0.0"
)


# -----------------------------------------
# CORS configuration
# -----------------------------------------

if settings.ENABLE_CORS:

    app.add_middleware(
        CORSMiddleware,
        allow_origins=["*"],  # restrict in production
        allow_credentials=True,
        allow_methods=["*"],
        allow_headers=["*"],
    )


# -----------------------------------------
# Startup event
# -----------------------------------------

@app.on_event("startup")
async def startup_event():

    logger.info("===================================")
    logger.info(f"Starting {settings.APP_NAME}")
    logger.info(f"Environment: {settings.APP_ENV}")
    logger.info(f"Vector DB Path: {settings.VECTOR_DB_PATH}")
    logger.info("===================================")


# -----------------------------------------
# Health check endpoint
# -----------------------------------------

@app.get("/health")
def health_check():

    return {
        "status": "healthy",
        "service": settings.APP_NAME
    }


# -----------------------------------------
# Register routers
# -----------------------------------------

app.include_router(chat_router)
app.include_router(ingest_router)