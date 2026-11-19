"""Shared HTTP and validation helpers for the synthetic routing example."""

import json
import logging
import math
import socket
from http.server import BaseHTTPRequestHandler
from urllib.error import HTTPError, URLError
from urllib.request import HTTPRedirectHandler, Request, build_opener

MAX_BODY = 65536
TIMEOUT = 3


class InvalidRequest(ValueError):
    pass


class DeliveryError(Exception):
    def __init__(self, message, timeout=False):
        super().__init__(message)
        self.timeout = timeout


def _object_without_duplicates(pairs):
    result = {}
    for key, value in pairs:
        if key in result:
            raise InvalidRequest("Duplicate JSON field")
        result[key] = value
    return result


def _finite_float(value):
    number = float(value)
    if not math.isfinite(number):
        raise InvalidRequest("Invalid JSON number")
    return number


def _invalid_constant(value):
    raise InvalidRequest("Invalid JSON number")


def parse_json(data):
    try:
        return json.loads(
            data.decode("utf-8"),
            object_pairs_hook=_object_without_duplicates,
            parse_constant=_invalid_constant,
            parse_float=_finite_float,
        )
    except (UnicodeDecodeError, ValueError, RecursionError) as error:
        raise InvalidRequest("Invalid JSON") from error


def validate_patient(record):
    if not isinstance(record, dict):
        raise InvalidRequest("Patient record must be a JSON object")
    patient_id = record.get("patient_id")
    if not isinstance(patient_id, str) or not patient_id.strip():
        raise InvalidRequest("patient_id must be a non-empty string")
    if type(record.get("pacient_policia")) is not bool:
        raise InvalidRequest("pacient_policia must be a boolean")
    return record


class NoRedirect(HTTPRedirectHandler):
    def redirect_request(self, req, fp, code, msg, headers, newurl):
        return None


def post_json(url, payload):
    request = Request(url, data=json.dumps(payload, allow_nan=False).encode("utf-8"),
                      headers={"Content-Type": "application/json"}, method="POST")
    try:
        with build_opener(NoRedirect).open(request, timeout=TIMEOUT) as response:
            body = response.read(MAX_BODY + 1)
            if len(body) > MAX_BODY:
                raise DeliveryError("Response too large")
            return parse_json(body)
    except HTTPError as error:
        raise DeliveryError("Destination returned HTTP {}".format(error.code)) from error
    except (socket.timeout, TimeoutError) as error:
        raise DeliveryError("Destination timed out", timeout=True) from error
    except URLError as error:
        raise DeliveryError("Destination communication failed",
                            timeout=isinstance(error.reason, (socket.timeout, TimeoutError))) from error
    except (OSError, InvalidRequest) as error:
        raise DeliveryError("Invalid response or communication failure") from error


class JsonHandler(BaseHTTPRequestHandler):
    def log_message(self, format, *args):
        # Default access logs include the request path, which may contain patient data.
        return

    def respond(self, status, payload):
        body = json.dumps(payload).encode("utf-8")
        self.send_response(status)
        self.send_header("Content-Type", "application/json")
        self.send_header("Content-Length", str(len(body)))
        self.end_headers()
        self.wfile.write(body)

    def do_POST(self):
        if self.path != "/patients":
            self.respond(404, {"error": "Not found"})
            return
        if self.headers.get_content_type() != "application/json":
            self.respond(415, {"error": "Content-Type must be application/json"})
            return
        lengths = self.headers.get_all("Content-Length", [])
        if (self.headers.get("Transfer-Encoding") is not None or len(lengths) != 1
                or not lengths[0].isascii() or not lengths[0].isdigit()):
            self.respond(400, {"error": "A valid Content-Length is required"})
            return
        if len(lengths[0]) > 10:
            self.respond(413, {"error": "Request too large"})
            return
        length = int(lengths[0])
        if length > MAX_BODY:
            self.respond(413, {"error": "Request too large"})
            return
        try:
            record = validate_patient(parse_json(self.rfile.read(length)))
        except InvalidRequest as error:
            self.respond(400, {"error": str(error)})
            return
        self.handle_patient(record)


def serve(handler, host, port):
    from http.server import ThreadingHTTPServer

    logging.basicConfig(level=logging.INFO, format="%(levelname)s %(message)s")
    with ThreadingHTTPServer((host, port), handler) as server:
        logging.info("Listening on %s:%s", host, server.server_port)
        server.serve_forever()
