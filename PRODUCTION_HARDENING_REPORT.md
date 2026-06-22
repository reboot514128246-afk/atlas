# Production Hardening Report — Netflix Atlas

## Executive Summary
This report details the security audit and hardening of the Netflix Atlas codebase. Critical vulnerabilities in the Atlas Stack Language (ASL) interpreter and the `StringFormatter` utility were identified and fixed. Specifically, several stack manipulation words could be used to crash the service via `IndexOutOfBoundsException`, and the string formatting utility lacked total output length limits, making it susceptible to memory exhaustion attacks.

## Methodology
The audit followed a structured DISCOVER -> DEMONSTRATE -> FIX workflow.
- **Deep Discovery:** Exhaustive analysis of input handling across `atlas-core`, `atlas-webapi`, and `atlas-postgres`.
- **Fuzzing & Edge Cases:** Tested for OOM, CPU exhaustion, and crash-inducing inputs (negative indices, huge expansions).
- **Zero False Positives:** Every reported issue was demonstrated using standalone scripts in `atlas-core/src/test/scala/com/netflix/atlas/hardening/`.

## Findings Table

| ID | Finding | Severity | Confidence | Status |
|----|---------|----------|------------|--------|
| SF-01 | StringFormatter Memory Exhaustion | MEDIUM | PROVEN | FIXED |
| SV-01 | StandardVocabulary `:pick` Crash | HIGH | PROVEN | FIXED |
| SV-02 | StandardVocabulary `:roll` Crash | HIGH | PROVEN | FIXED |

## Per-Finding Details

### SF-01: StringFormatter Memory Exhaustion
- **File:** `atlas-core/src/main/scala/com/netflix/atlas/core/util/StringFormatter.scala`
- **Scenario:** A malicious pattern like `"%256s" * 1000` combined with many arguments could lead to huge memory allocations.
- **Impact:** Denial of Service (DoS) via memory exhaustion (OOM).
- **Fix:** Introduced `MaxTotalLength` (65,536 characters) for formatted strings.
- **Verification:** `com.netflix.atlas.hardening.StringFormatter_84_MEDIUM_MemoryExhaustion`

### SV-01: StandardVocabulary `:pick` Crash
- **File:** `atlas-core/src/main/scala/com/netflix/atlas/core/stacklang/StandardVocabulary.scala`
- **Scenario:** Calling `:pick` with an index that is negative or greater than the current stack size (e.g., `a,b,2,:pick`).
- **Impact:** Immediate crash of the interpreter thread due to `IndexOutOfBoundsException`.
- **Fix:** Added bounds checks in the `matcher` to ensure the word only matches when the index is valid.
- **Verification:** `com.netflix.atlas.hardening.StandardVocabulary_393_HIGH_PickCrash`

### SV-02: StandardVocabulary `:roll` Crash
- **File:** `atlas-core/src/main/scala/com/netflix/atlas/core/stacklang/StandardVocabulary.scala`
- **Scenario:** Similar to `:pick`, calling `:roll` with an out-of-bounds index (e.g., `a,b,2,:roll`).
- **Impact:** Immediate crash due to `IndexOutOfBoundsException`.
- **Fix:** Added bounds checks in the `matcher`.
- **Verification:** `com.netflix.atlas.hardening.StandardVocabulary_534_HIGH_RollCrash`

## False Positives Dropped
- **SQL Injection in Postgres:** Initially suspected, but `SqlUtils.scala` correctly uses `escapeLiteral` and `escapeIdentifier` for all user-controllable parts of the queries (tag keys, values, and grouping labels).
- `:ndrop` and `:nlist` crashes:** Investigation showed these words use `List.drop` and `List.take`, which are inherently safe against out-of-bounds indices in Scala.

## Architectural Gaps
- **Lack of Global Stack Memory Limit:** While individual stack items are limited, a very large number of small items could still lead to high memory usage.
- **Lack of Rate Limiting at API Layer:** The `webapi` modules do not appear to have built-in rate limiting, which is necessary for production deployment in untrusted environments.

## Appendix: Test Scripts
All test scripts are located in `atlas-core/src/test/scala/com/netflix/atlas/hardening/`.
They can be run using:
```bash
project/sbt "atlas-core/Test/runMain com.netflix.atlas.hardening.<ClassName>"
```
