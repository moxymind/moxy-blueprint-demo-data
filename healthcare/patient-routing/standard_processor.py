"""Module D: standard patient processor."""

from common import serve
from processor import processor_handler


if __name__ == "__main__":
    serve(processor_handler("standard"), "127.0.0.1", 8003)
