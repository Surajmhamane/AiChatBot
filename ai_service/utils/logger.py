import logging
import os
from logging.handlers import RotatingFileHandler

from config.settings import settings


LOG_DIR = "logs"
os.makedirs(LOG_DIR, exist_ok=True)

LOG_FILE = os.path.join(LOG_DIR, "ai_service.log")


def get_logger():

    logger = logging.getLogger("ai_service")

    if logger.handlers:
        return logger

    logger.setLevel(settings.LOG_LEVEL)

    log_format = logging.Formatter(
        "%(asctime)s | %(levelname)s | %(name)s | %(message)s"
    )

    # ---------------------------------
    # Console Handler
    # ---------------------------------

    console_handler = logging.StreamHandler()
    console_handler.setFormatter(log_format)

    # ---------------------------------
    # File Handler with rotation
    # ---------------------------------

    file_handler = RotatingFileHandler(
        LOG_FILE,
        maxBytes=5 * 1024 * 1024,  # 5 MB
        backupCount=5
    )

    file_handler.setFormatter(log_format)

    logger.addHandler(console_handler)
    logger.addHandler(file_handler)

    return logger


logger = get_logger()