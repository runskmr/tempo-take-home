# Tempo take-home assessment

This repository contains both parts of the assessment:

- `src/main/kotlin/Hierarchy.kt` implements hierarchy filtering.
- `src/test/kotlin/HierarchyTest.kt` covers the supplied example and edge cases.
- `SimpleCacheReview.md` contains the production-readiness review of `SimpleCache`.

## Running the tests

Requirements: JDK 17 and Gradle 8.x.

```shell
gradle test
```

The filter performs one pass over the hierarchy and uses arrays for both its output and per-depth state. Its time complexity is O(n), and its auxiliary space complexity is O(n).
