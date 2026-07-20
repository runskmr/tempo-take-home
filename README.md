# Tempo take-home assessment

This repository contains my solutions for both parts of the assessment:

- `src/main/kotlin/Hierarchy.kt` implements hierarchy filtering.
- `src/test/kotlin/HierarchyTest.kt` covers the supplied example and edge cases.
- `SimpleCacheReview.md` contains the production-readiness review of `SimpleCache`.

## Running the tests

Requirements: JDK 17 and Gradle 8.x.

```shell
gradle test
```

The filter walks the hierarchy once, keeping track of whether the parent at each depth passed the predicate. It runs in O(n) time and uses O(n) additional space.
