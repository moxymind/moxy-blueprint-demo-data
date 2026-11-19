import http.client
import json
import socket
import threading
import unittest
from contextlib import redirect_stdout
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from io import StringIO
from unittest.mock import patch

from common import DeliveryError, InvalidRequest
from processor import processor_handler
from producer import main, send_patient
from router import router_handler


class RoutingTest(unittest.TestCase):
    def setUp(self):
        self.servers = []
        self.received = {"police": [], "standard": []}
        urls = {}
        for kind in self.received:
            base = processor_handler(kind)
            received = self.received[kind]

            class RecordingProcessor(base):
                pass

            # Bind the collection for each handler rather than the loop variable.
            RecordingProcessor.handle_patient = self._recording_handler(base, received)
            urls[kind] = self.start_server(RecordingProcessor)
        self.router_url = self.start_server(router_handler(urls["police"], urls["standard"]))

    @staticmethod
    def _recording_handler(base, received):
        def handle_patient(handler, record):
            received.append(record)
            base.handle_patient(handler, record)
        return handle_patient

    def tearDown(self):
        for server, thread in reversed(self.servers):
            server.shutdown()
            server.server_close()
            thread.join()

    def start_server(self, handler):
        server = ThreadingHTTPServer(("127.0.0.1", 0), handler)
        thread = threading.Thread(target=server.serve_forever, daemon=True)
        thread.start()
        self.servers.append((server, thread))
        return "http://127.0.0.1:{}/patients".format(server.server_port)

    def request(self, body, content_type="application/json", path="/patients"):
        port = self.servers[-1][0].server_port
        connection = http.client.HTTPConnection("127.0.0.1", port, timeout=3)
        try:
            connection.request("POST", path, body=body, headers={"Content-Type": content_type})
            response = connection.getresponse()
            return response.status, json.loads(response.read())
        finally:
            connection.close()

    def test_both_routes_deliver_only_to_selected_processor(self):
        self.assertEqual(send_patient("SYN-1", self.router_url),
                         {"status": "processed", "destination": "police"})
        self.assertEqual(len(self.received["police"]), 1)
        self.assertEqual(self.received["standard"], [])
        status, response = self.request(b'{"patient_id":"SYN-2","pacient_policia":false}')
        self.assertEqual((status, response), (200, {"status": "processed", "destination": "standard"}))
        self.assertEqual(self.received["police"],
                         [{"patient_id": "SYN-1", "pacient_policia": True}])
        self.assertEqual(self.received["standard"],
                         [{"patient_id": "SYN-2", "pacient_policia": False}])

    def test_additional_fields_are_forwarded(self):
        patient = {"patient_id": "SYN-3", "pacient_policia": False,
                   "details": {"example": [1, 2]}}
        status, response = self.request(json.dumps(patient))
        self.assertEqual((status, response["destination"]), (200, "standard"))
        self.assertEqual(self.received["standard"], [patient])
        self.assertEqual(self.received["police"], [])

    def test_invalid_requests_never_reach_a_processor(self):
        for body in (
            b"not-json", b"[]", b"{}", b'{"patient_id":"","pacient_policia":true}',
            b'{"patient_id":"X","pacient_policia":1}',
            b'{"patient_id":"X","pacient_policia":"false"}',
            b'{"patient_id":"X","pacient_policia":true,"pacient_policia":false}',
            b'{"patient_id":"X","pacient_policia":true,"x":NaN}',
            b'{"patient_id":"X","pacient_policia":true,"x":1e400}',
        ):
            with self.subTest(body=body):
                self.assertEqual(self.request(body)[0], 400)
        self.assertEqual(self.request(b"{}", "text/plain")[0], 415)
        self.assertEqual(self.request(b"{}", path="/unknown")[0], 404)
        self.assertEqual(self.request(b"x" * 65537)[0], 413)
        self.assertEqual(self.received, {"police": [], "standard": []})

    def test_producer_reports_invalid_input_and_router_failure(self):
        with self.assertRaises(InvalidRequest):
            send_patient("", self.router_url)
        with socket.socket() as sock:
            sock.bind(("127.0.0.1", 0))
            port = sock.getsockname()[1]
        with self.assertRaises(DeliveryError):
            send_patient("SYN", "http://127.0.0.1:{}/patients".format(port))
        self.assertEqual(self.received, {"police": [], "standard": []})

    def test_producer_cli_always_sends_police_flag(self):
        with patch("sys.argv", ["producer.py", "SYN-CLI"]), \
             patch("producer.post_json", return_value={"status": "processed", "destination": "police"}) as post, \
             redirect_stdout(StringIO()):
            self.assertEqual(main(), 0)
        post.assert_called_once_with("http://127.0.0.1:8001/patients",
                                     {"patient_id": "SYN-CLI", "pacient_policia": True})

    def test_processors_reject_wrong_flag(self):
        for kind, flag, index in (("police", False, 0), ("standard", True, 1)):
            server = self.servers[index][0]
            connection = http.client.HTTPConnection("127.0.0.1", server.server_port, timeout=3)
            try:
                body = json.dumps({"patient_id": "SYN", "pacient_policia": flag})
                connection.request("POST", "/patients", body,
                                   {"Content-Type": "application/json"})
                response = connection.getresponse()
                self.assertEqual(response.status, 400, kind)
                response.read()
            finally:
                connection.close()

    def test_unavailable_processor_returns_error_without_using_other(self):
        with socket.socket() as sock:
            sock.bind(("127.0.0.1", 0))
            port = sock.getsockname()[1]
        self.start_server(router_handler("http://127.0.0.1:{}/patients".format(port),
                                         self.router_url))
        status, response = self.request(b'{"patient_id":"X","pacient_policia":true}')
        self.assertEqual(status, 502)
        self.assertIn("error", response)
        self.assertEqual(self.received, {"police": [], "standard": []})

    def test_timeout_and_bad_confirmation_are_errors(self):
        body = b'{"patient_id":"X","pacient_policia":true}'
        with patch("router.post_json", side_effect=DeliveryError("Destination timed out", True)):
            self.assertEqual(self.request(body)[0], 504)
        with patch("router.post_json", return_value={"status": "processed", "destination": "standard"}):
            self.assertEqual(self.request(body)[0], 502)
        self.assertEqual(self.received, {"police": [], "standard": []})

    def test_redirect_is_not_followed(self):
        target_url = self.router_url

        class Redirect(BaseHTTPRequestHandler):
            def do_POST(self):
                self.send_response(307)
                self.send_header("Location", target_url)
                self.end_headers()

            def log_message(self, format, *args):
                return

        redirect_url = self.start_server(Redirect)
        self.start_server(router_handler(redirect_url, target_url))
        status, _ = self.request(b'{"patient_id":"X","pacient_policia":true}')
        self.assertEqual(status, 502)
        self.assertEqual(self.received, {"police": [], "standard": []})


if __name__ == "__main__":
    unittest.main()
