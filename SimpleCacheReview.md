# SimpleCache review

`ConcurrentHashMap` makes the basic reads and writes thread-safe, but I would not use this cache in production as it is.

The main issue is that expired entries are never removed. `get` returns `null` after the TTL, but the key and value stay in the map. This means memory usage can continue to grow, and `size()` includes entries that can no longer be returned. Removing an expired entry during `get` would help, although it should use `cache.remove(key, entry)`. A normal `remove(key)` could accidentally remove a newer value written by another thread.

I would also make the TTL configurable instead of hard-coding one minute. A `Duration` constructor parameter would make the unit clear. For checking elapsed time, `System.nanoTime()` is a better choice than `System.currentTimeMillis()` because the wall clock can change. Passing in the time source would make expiration easier to test as well.

There should also be a maximum cache size. Even with expiration, a large number of new keys within one minute could use too much memory. The nullable generic types are another small issue because `ConcurrentHashMap` does not allow null keys or values; declaring them as `K : Any` and `V : Any` would make that clear at compile time.

For production, I would use a library such as Caffeine rather than building the eviction and cleanup logic here. It already supports expiration, size limits, concurrent access, and useful cache metrics.
