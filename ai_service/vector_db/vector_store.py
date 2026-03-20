import time

from langchain_chroma import Chroma
from langchain_openai import OpenAIEmbeddings

from config.settings import settings
from utils.logger import logger


# -----------------------------------------
# Initialize embedding model
# -----------------------------------------

embedding_function = OpenAIEmbeddings(
    api_key=settings.OPENAI_API_KEY
)


# -----------------------------------------
# Initialize vector database
# -----------------------------------------

vector_store = Chroma(
    persist_directory=settings.VECTOR_DB_PATH,
    embedding_function=embedding_function
)


def add_documents(documents):
    """
    Store document chunks in vector database
    """

    start_time = time.time()

    try:

        logger.info(f"Vector DB insert started | chunks={len(documents)}")

        vector_store.add_documents(documents)

        duration = round(time.time() - start_time, 3)

        logger.info(
            f"Vector DB insert completed | chunks={len(documents)} | time={duration}s"
        )

    except Exception as e:

        logger.exception("Vector DB insert failed")

        raise


def search_documents(query: str, document_id: int):
    """
    Retrieve relevant document chunks using vector similarity
    """

    start_time = time.time()

    try:

        logger.info(
            f"Vector search started | document_id={document_id} | query='{query}'"
        )

        results = vector_store.similarity_search(
            query=query,
            k=settings.RETRIEVAL_TOP_K,
            filter={"document_id": document_id}
        )

        duration = round(time.time() - start_time, 3)

        logger.info(
            f"Vector search completed | results={len(results)} | time={duration}s"
        )

        return results

    except Exception as e:

        logger.exception("Vector search failed")

        return []
    
def hybrid_search(query: str, document_id: int):

    logger.info("Running hybrid search")

    vector_results = vector_store.similarity_search(
        query=query,
        k=settings.RETRIEVAL_TOP_K,
        filter={"document_id": document_id}
    )

    # For now return vector results
    # Later we can combine keyword results
    return vector_results