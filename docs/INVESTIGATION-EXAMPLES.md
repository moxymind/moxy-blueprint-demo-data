# Investigation examples

Synthetic offline examples only; not production code, clinical guidance, or
travel policy. New investigation classes demonstrate local in-memory behavior
and explicitly unfinished operations. They do not prove a fix was deployed.
Historical and draft guidance is deliberately retained under topic folders.

After compiling with the command in DEMO-DATA.md, run the additional checks:

```bash
java -cp out demo.general.BookingInvestigationTest
java -cp out demo.healthcare.DischargeInvestigationTest
java -cp out demo.healthcare.DocumentationExamplesTest
java -cp out demo.healthcare.ExtendedInvestigationTest
java -cp out demo.railway.RailwayInvestigationTest
```

No pull request or failed CI check is represented by these files. Investigate
the Jira and Confluence scenarios before drawing conclusions about current
behavior, deployment, or authoritative business policy.
