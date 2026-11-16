# Discharge summary pathway investigation

Synthetic material, not clinical guidance. MDT-78 delivered the standard
pathway only; MDT-85 reports missing summaries outside it. The sample service
returns a fictional standard summary and rejects unsupported pathways. It is
not connected to patient history. Emergency and transfer requirements need
assessment before implementing a production path.

Confluence: Discharge summary pathway review; Records correction and summary
follow-up.

`SummaryPathwayInvestigation.java` compares synthetic pathway observations; it
does not generate summaries or verify that any patient history was updated.
