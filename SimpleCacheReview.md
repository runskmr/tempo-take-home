# `SimpleCache` production-readiness review

`ConcurrentHashMap` makes individual map operations thread-safe, and `CacheEntry` is immutable, so readers will not observe a partially constructed entry. Those properties are useful, but they do not make the cache production-ready under the stated workload.

## 1. Entries are never evicted

An expired entry makes `get` return `null`, but it remains in the map. The cache will therefore retain every distinct key and value ever inserted. In a long-running process this creates unbounded memory growth and can eventually cause excessive garbage collection or an out-of-memory failure.

Expiration needs to remove entries. Lazy removal during `get` can help, but it is not sufficient for entries that are never read again. A size limit with an eviction policy, periodic maintenance, or a proven cache library such as Caffeine would provide a predictable memory bound.

## 2. Removing an expired entry requires a conditional operation

A naive fix such as `cache.remove(key)` inside `get` would introduce a race:

1. A reader obtains an expired entry.
2. A writer replaces it with a fresh entry for the same key.
3. The reader removes the key and accidentally deletes the fresh value.

Lazy cleanup should use `cache.remove(key, entry)`, which removes the mapping only if it still refers to the expired entry observed by that reader.

## 3. `size()` does not report the number of usable entries

Because expired mappings remain stored, `size()` includes values that `get()` treats as absent. Callers and monitoring could see a large cache even when none of its entries are usable.

There is also no atomic snapshot while updates are in progress. `ConcurrentHashMap.size()` is suitable for approximate monitoring under concurrent mutation, but it should not be used as a consistency guarantee. The API should define whether size means stored mappings or live mappings and document that concurrency semantics. Maintaining an exact live count is possible, but adds synchronization and expiration-maintenance cost.

## 4. Wall-clock time is unsafe for measuring elapsed TTL

`System.currentTimeMillis()` can move forwards or backwards when the system clock is corrected. A backward adjustment can keep entries alive much longer than intended; a forward adjustment can expire many entries immediately. Millisecond resolution is also unnecessary for this calculation.

Elapsed time should be measured with a monotonic source such as `System.nanoTime()`. The time source should be injected behind a small interface or function so expiration behaviour can be tested deterministically without sleeps.

## 5. The cache has no capacity limit or eviction policy

Even with correct expiration cleanup, a burst of unique keys within the one-minute TTL can exceed available memory. This is especially important when values are large or traffic is untrusted. Production configuration should include a maximum weight or entry count and define which entries are evicted when that limit is reached.

## 6. The generic API permits nullable types that the map rejects

Kotlin allows callers to instantiate this class with nullable type arguments, but `ConcurrentHashMap` rejects null keys and values at runtime. This makes apparently valid calls fail with `NullPointerException`. The type parameters should be declared as non-null (`K : Any, V : Any`) or the restriction should at least be part of the public contract.

## 7. Expiration policy is hard-coded

The TTL cannot be configured per cache or per entry. The bare integer also hides the unit and makes policy changes require a code change. Accepting a validated `Duration` in the constructor would make the intent explicit and allow different caches to use appropriate policies.

The intended expiration semantics should also be documented: this implementation is expire-after-write, not expire-after-access, and an entry is expired exactly at the TTL boundary.

## 8. Loading behaviour is outside the cache and can cause a stampede

The API only exposes `get` and `put`. If many threads miss the same popular key, they can all perform the same expensive load before calling `put`. Under the stated concurrency this can overload a database or downstream service.

If the cache is responsible for loading values, it should offer a per-key atomic loading operation and define how failures and null results are handled. If loading is deliberately outside its responsibility, that limitation should be explicit so callers provide request coalescing where needed.

## Recommendation

For production, I would normally use Caffeine rather than implement expiration, maximum-size eviction, maintenance, statistics, and concurrent loading from scratch. If a custom implementation is required, I would first define its consistency and expiration contract, use a monotonic injectable ticker, enforce a capacity bound, conditionally remove stale entries, and add concurrent tests for replacement-versus-expiration races and load coalescing.
