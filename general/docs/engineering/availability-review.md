# Availability review - working notes

Synthetic investigation. The synchronized in-memory `SlotInventory` is a
local experiment, not evidence that the reported cross-process double-booking
bug is fixed. It has no database, distribution, or release record.

The Jira task "Show available appointment slots" says the standard test passed;
support later reported stale availability. Confluence's Appointment
availability investigation notes a fix under review and no deployment record.
TODO: reproduce simultaneous requests across instances and link release evidence.
