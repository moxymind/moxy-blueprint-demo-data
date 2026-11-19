"""Module B: validate each patient and forward it to one processor."""

import logging

from common import DeliveryError, JsonHandler, post_json, serve


def router_handler(police_url, standard_url):
    class Router(JsonHandler):
        def handle_patient(self, record):
            destination = "police" if record["pacient_policia"] else "standard"
            url = police_url if destination == "police" else standard_url
            try:
                result = post_json(url, record)
                if result != {"status": "processed", "destination": destination}:
                    raise DeliveryError("Invalid processor confirmation")
            except DeliveryError as error:
                logging.warning("Failed to deliver to %s processor: %s", destination, error)
                self.respond(504 if error.timeout else 502, {"error": str(error)})
                return
            self.respond(200, result)

    return Router


if __name__ == "__main__":
    serve(router_handler("http://127.0.0.1:8002/patients",
                         "http://127.0.0.1:8003/patients"), "127.0.0.1", 8001)
