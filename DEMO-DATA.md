# Synthetic cross-domain demo

This repository contains fictional, offline Java examples and documentation for
appointment booking, patient discharge, and railway disruption. They illustrate
selected Jira and Confluence scenarios; they are not production software,
clinical guidance, travel policy, or evidence of any deployed system.

Each topic contains `src/`, `test/`, and `docs/`. The code compares historical
and proposed rules without resolving policy conflicts. Use synthetic data only.

To compile and run the standalone examples with JDK 8 or later:

```bash
mkdir -p out
javac -d out $(find general/src general/test healthcare/src healthcare/test railway/src railway/test -name '*.java')
java -cp out demo.general.BookingExampleTest
java -cp out demo.healthcare.DischargeExampleTest
java -cp out demo.railway.RailwayExampleTest
```

The examples are not connected to Jira, Confluence, or real services.
