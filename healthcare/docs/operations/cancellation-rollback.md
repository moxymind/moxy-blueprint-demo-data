# Cancellation and rollback (unfinished)

Synthetic work item MDT-81 asks how to handle bed release, billing, and sent
notifications after cancellation. No general rollback was agreed. TODO: record
decision owners, review each downstream effect, and define an authorized
correction process. No automatic rollback or notification delivery is modeled.
Confluence: Cancelled discharge follow-up (unfinished).

`CancellationReview.java` captures the effects that need human review. It does
not reverse a discharge, release a bed, change billing, or send messages.
