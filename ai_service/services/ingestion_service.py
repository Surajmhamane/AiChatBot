import time
from pathlib import Path

from langchain_community.document_loaders import PyPDFLoader
from langchain_text_splitters import RecursiveCharacterTextSplitter

from vector_db.vector_store import add_documents
from config.settings import settings
from utils.logger import logger


def ingest_document(file_path: str, document_id: int):

    start_time = time.time()

    logger.info(f"Starting ingestion | document_id={document_id} | file={file_path}")

    try:

        # --------------------------------------
        # Validate file existence
        # --------------------------------------

        path = Path(file_path)

        if not path.exists():
            raise FileNotFoundError(f"File not found: {file_path}")

        # --------------------------------------
        # Load document
        # --------------------------------------

        loader = PyPDFLoader(file_path)
        pages = loader.load()

        logger.info(f"Loaded document pages | document_id={document_id} | pages={len(pages)}")

        # --------------------------------------
        # Text splitter configuration
        # --------------------------------------

        splitter = RecursiveCharacterTextSplitter(
            chunk_size=settings.CHUNK_SIZE,
            chunk_overlap=settings.CHUNK_OVERLAP
        )

        # --------------------------------------
        # Split document into chunks
        # --------------------------------------

        chunks = splitter.split_documents(pages)

        logger.info(
            f"Chunking completed | document_id={document_id} | chunks_created={len(chunks)}"
        )

        # --------------------------------------
        # Add metadata to chunks
        # --------------------------------------

        for i, chunk in enumerate(chunks):

            chunk.metadata["document_id"] = document_id
            chunk.metadata["chunk_id"] = i
            chunk.metadata["source"] = file_path
            chunk.metadata["filename"] = path.name
            chunk.metadata["ingestion_timestamp"] = int(time.time())

        # --------------------------------------
        # Store in vector database
        # --------------------------------------

        add_documents(chunks)

        duration = round(time.time() - start_time, 3)

        logger.info(
            f"Ingestion completed | document_id={document_id} | "
            f"chunks_stored={len(chunks)} | duration={duration}s"
        )

        return len(chunks)

    except Exception as e:

        logger.exception(
            f"Ingestion failed | document_id={document_id} | error={str(e)}"
        )

        raise