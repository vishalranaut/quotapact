# Entitlements

## Goal

Explain plan eligibility at a historical instant.

## Decision

A rule has separate business validity and recording intervals. For each query, project the visible history at the requested knowledge time, then resolve competing grants by priority and the latest recording. If priority and recording time both tie, denial wins. The final tiebreaker is the rule ID. Return the winning rule and ordered alternatives as evidence.

## Constraints

Evaluate a single entitlement per request. Time intervals are half-open and represented as integer ticks. The caller authenticates the subject and supplies the applicable policy history.

## Verification

Vary the knowledge time independently of business time. Check which policy is visible and which one wins. Run [the checks](../src/test/java/dev/ranaut/EngineTest.java) with `bash verify.sh`. The optional `bash benchmark.sh` measures the full verification cycle, including tool startup and compilation where applicable.
