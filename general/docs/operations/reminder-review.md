# Reminder review (unfinished)

Synthetic handover, last reviewed 2025. ReminderQueue models queued reminders;
replacement after rescheduling explicitly raises an error and does not remove
the old reminder. It is not a delivery implementation. The Jira bug reports
both old and new reminder times during a trial; Confluence's Reminder queue
check still lacks delivery logs. Owner and recovery steps: not yet agreed.
