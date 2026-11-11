# Replacement seat visibility review

Synthetic working notes for Rail R07, R12, and B02. A local synchronized
SeatInventory holds one seat in memory, but it does not coordinate channels,
persist bookings, or update station views. It does not prove a fix for the
reported missing reservation or concurrent-booking concerns.

Confluence: Rail replacement seat review; Rail disruption status synchronization.
TODO: compare station and customer states with synthetic evidence.
