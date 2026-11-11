# Appointment booking journey

Synthetic scenario, not an actual service or production release.

The 2022 request requires 24 hours' notice for cancellation; a 2024 request
allows cancellation until the start. The `BookingPolicy` examples compare the
rules without choosing the effective one. Ask the policy owner for a decision.

The rescheduling example preserves an original time after a failed change. It
does not implement slot reservation, reminders, message retries, persistence,
or concurrency; Jira describes reports of double bookings and old reminders.
See Confluence: Appointment booking journey (2025 draft), Booking cancellation
policy (2022 guide), and Customer cancellation guidance (2024 proposal).
