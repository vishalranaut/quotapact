# Contributing

Run `bash verify.sh` before proposing changes. Include a minimal reproducer for each behavioral fix. Update [src/test/java/dev/ranaut/EngineTest.java](src/test/java/dev/ranaut/EngineTest.java) and describe the effect on memory use and running time.

Evaluate a single entitlement per request. Time intervals are half-open and represented as integer ticks. The caller authenticates the subject and supplies the applicable policy history.
