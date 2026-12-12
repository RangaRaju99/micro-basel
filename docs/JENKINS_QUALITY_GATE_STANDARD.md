# Jenkins Quality Gate Standard

Jenkins runs `scripts/aggregate-jacoco.ps1` after Maven verification.

The gate requires 95% aggregate line coverage and 90% aggregate branch coverage. The current Phase 18 result does not meet the gate, so Jenkins should fail before packaging/deployment.
