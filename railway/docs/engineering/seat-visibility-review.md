# Replacement seat visibility review

Synthetic working notes for MDT-139, MDT-144, and MDT-148. A local synchronized
SeatInventory holds one seat in memory, but it does not coordinate channels,
persist bookings, or update station views. It does not prove a fix for the
reported missing reservation or concurrent-booking concerns.

Confluence: Rail replacement seat review; Rail disruption status synchronization.
TODO: compare station and customer states with synthetic evidence.
