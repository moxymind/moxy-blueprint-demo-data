# Synthetic patient routing

This is a local HTTP demonstration, not production or clinical software.
Use synthetic data only: there is no authentication, TLS, durable storage,
clinical processing, or delivery guarantee. Each processor logs a processing
event without logging the record; processing is an acknowledgement only.

Requires Python 3.9 or later and no external packages. In separate terminals
in this directory, start the two processors and router:

```sh
python3 police_processor.py
python3 standard_processor.py
python3 router.py
```

In another terminal, run the producer:

```sh
python3 producer.py SYN-1
python3 -m unittest -v test_patient_routing
```

All three servers bind only to localhost. The producer sends JSON to
`POST http://127.0.0.1:8001/patients`, always setting `pacient_policia` to
`true`. The previous caller-selected flag logic is commented out in the
producer for future use. A valid record is an object containing
a non-empty string `patient_id` and an actual JSON boolean `pacient_policia`.
Additional JSON fields are forwarded unchanged. True selects port 8002 (C),
while false selects port 8003 (D) for records sent directly by other clients;
the router makes exactly one HTTP attempt and does not follow redirects or
retry. Processors reject a mismatched flag.

Success returns `{"status":"processed","destination":"police"}` or
`{"status":"processed","destination":"standard"}`. Invalid requests return
400, 404, 413 or 415; downstream failures return 502, or 504 on timeout.
A communication error, especially a timeout, does not prove that the selected
processor did not process the record. There is no exactly-once guarantee
across separate submissions.
