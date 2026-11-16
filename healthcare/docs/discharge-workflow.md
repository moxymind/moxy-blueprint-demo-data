# Discharge workflow review

Synthetic example only, not clinical or operational guidance.

MDT-70 describes historical doctor and nurse approval; MDT-72 describes doctor
approval alone for standard cases. Example methods show both interpretations;
they do not decide the policy for exceptional cases. MDT-76 requires manual
confirmation for emergency discharge. MDT-79 distinguishes a ward transfer,
and MDT-80 requires completion and ward confirmation before bed release.

`DischargeLifecycle` models those boundaries and records distinct lifecycle
events for MDT-82. It does not choose between the conflicting approval or
billing rules, synchronize administrative views (MDT-83), or define rollback
(MDT-81). Discharge completion must already have been authorized by its caller.
See Confluence: Bed release and ward transfers; Discharge status and audit
investigation.

Billing rules MDT-73 and MDT-74 conflict without an approved superseding
decision. The sample implements neither. MDT-77 is a task orchestration pilot,
not automatic discharge. No code here is evidence of deployment.
See Confluence: Discharge process overview (2024 draft), Ward discharge
approvals (2013 working guide), and Billing at discharge (unresolved policy notes).
