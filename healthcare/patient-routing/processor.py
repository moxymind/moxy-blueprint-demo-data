"""Shared processor implementation for the two independent destinations."""

import logging

from common import JsonHandler


def processor_handler(kind):
    if kind not in ("police", "standard"):
        raise ValueError("Invalid processor kind")

    class Processor(JsonHandler):
        def handle_patient(self, record):
            if record["pacient_policia"] != (kind == "police"):
                self.respond(400, {"error": "Patient sent to the wrong processor"})
                return
            logging.info("Processed synthetic %s patient", kind)
            self.respond(200, {"status": "processed", "destination": kind})

    return Processor
