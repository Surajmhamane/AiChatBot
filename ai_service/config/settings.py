from pydantic_settings import BaseSettings
from functools import lru_cache


class Settings(BaseSettings):

    # -----------------------------
    # Application
    # -----------------------------
    APP_NAME: str = "AI Document Chat Service"
    APP_ENV: str = "development"
    DEBUG: bool = True

    # -----------------------------
    # OpenAI Configuration
    # -----------------------------
    OPENAI_API_KEY: str
    MODEL_NAME: str = "gpt-4o-mini"

    EMBEDDING_MODEL: str = "text-embedding-3-small"

    # -----------------------------
    # Vector Database
    # -----------------------------
    VECTOR_DB_PATH: str = "vector_db"

    # -----------------------------
    # Document Processing
    # -----------------------------
    CHUNK_SIZE: int = 500
    CHUNK_OVERLAP: int = 100

    # -----------------------------
    # Upload Configuration
    # -----------------------------
    UPLOAD_DIR: str = "uploads"
    MAX_UPLOAD_SIZE_MB: int = 20
    ALLOWED_FILE_TYPES: list[str] = ["pdf"]

    # -----------------------------
    # RAG Retrieval
    # -----------------------------
    RETRIEVAL_TOP_K: int = 4

    # -----------------------------
    # Logging
    # -----------------------------
    LOG_LEVEL: str = "INFO"

    # -----------------------------
    # Security
    # -----------------------------
    ENABLE_CORS: bool = True

    class Config:
        env_file = ".env"
        case_sensitive = True


# Singleton settings instance
@lru_cache()
def get_settings():
    return Settings()


settings = get_settings()