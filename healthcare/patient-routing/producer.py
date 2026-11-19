"""Module A: create a synthetic patient record and send it to the router."""

import argparse
import sys

from common import DeliveryError, InvalidRequest, post_json, validate_patient


# To restore caller-selected routing, use the former signature and record below.
# def send_patient(patient_id, police, router_url="http://127.0.0.1:8001/patients"):
def send_patient(patient_id, router_url="http://127.0.0.1:8001/patients"):
    # record = validate_patient({"patient_id": patient_id, "pacient_policia": police})
    record = validate_patient({"patient_id": patient_id, "pacient_policia": True})
    result = post_json(router_url, record)
    # expected = "police" if police else "standard"
    expected = "police"
    if result != {"status": "processed", "destination": expected}:
        raise DeliveryError("Invalid router confirmation")
    return result


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("patient_id", help="Synthetic patient ID")
    # parser.add_argument("--police", action="store_true", help="Route to the police processor")
    args = parser.parse_args()
    try:
        # result = send_patient(args.patient_id, args.police)
        result = send_patient(args.patient_id)
    except (DeliveryError, InvalidRequest) as error:
        print("Patient delivery failed: {}".format(error), file=sys.stderr)
        return 1
    print("Patient processed by {} processor".format(result["destination"]))
    return 0


if __name__ == "__main__":
    sys.exit(main())
