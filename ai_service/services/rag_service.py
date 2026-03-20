import time

from config.settings import settings
from vector_db.vector_store import search_documents
from openai import OpenAI
from utils.logger import logger


client = OpenAI(api_key=settings.OPENAI_API_KEY)

MAX_CONTEXT_CHARS = 4000


def build_context(docs):

    context_parts = []
    total_length = 0
    used_chunks = []

    for doc in docs:
        text = doc.page_content.strip()

        if total_length + len(text) > MAX_CONTEXT_CHARS:
            break

        context_parts.append(text)
        total_length += len(text)

        # track which chunks were used
        used_chunks.append(doc.metadata.get("chunk_id"))

    return "\n\n".join(context_parts), used_chunks


def answer_question(question: str, document_id: int):

    start_time = time.time()

    logger.info(
        f"RAG query started | document_id={document_id} | question='{question}'"
    )

    try:

        # ----------------------------------------
        # Retrieve relevant chunks
        # ----------------------------------------

        docs = search_documents(question, document_id)

        logger.info(f"Retrieved {len(docs)} chunks from vector store")

        if not docs:
            logger.warning("No relevant documents found")

            return {
                "answer": "I could not find relevant information in the uploaded documents.",
                "sources": []
            }

        # ----------------------------------------
        # Build context
        # ----------------------------------------

        context, used_chunks = build_context(docs)

        # ----------------------------------------
        # Prompt engineering
        # ----------------------------------------

        prompt = f"""
You are an AI assistant that answers questions using retrieved document context.

Rules:
- Use ONLY the provided context.
- If the answer is not present, say:
  "The document does not contain this information."
- Never fabricate information.

Context:
{context}

Question:
{question}

Answer:
"""

        # ----------------------------------------
        # LLM call
        # ----------------------------------------

        response = client.chat.completions.create(
            model=settings.MODEL_NAME,
            temperature=0,
            messages=[
                {
                    "role": "system",
                    "content": "You answer questions using retrieved document context only."
                },
                {
                    "role": "user",
                    "content": prompt
                }
            ]
        )

        answer = response.choices[0].message.content

        duration = round(time.time() - start_time, 3)

        logger.info(
            f"RAG response generated | time={duration}s | chunks_used={len(used_chunks)}"
        )

        return {
            "answer": answer,
            "sources": used_chunks
        }

    except Exception:

        logger.exception("RAG pipeline failed")

        return {
            "answer": "An error occurred while generating the answer.",
            "sources": []
        }