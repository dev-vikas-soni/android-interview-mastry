# Android Rendering, Storage & Threading

## 1. Main thread and responsiveness

The main thread processes input and coordinates UI traversal. Long blocking work can delay input, layout, drawing, and lifecycle callbacks. A background thread is not automatically safe: synchronize shared state, bound concurrency, and marshal UI updates to the correct thread.

## 2. View rendering pipeline

At a high level, invalidation and traversal lead to measure, layout, and draw work. Custom Views should avoid expensive allocations and computation in frequently called drawing/layout methods. Reuse objects where safe and profile before micro-optimizing.

## 3. Storage choices

| Storage | Suitable data | Considerations |
|---|---|---|
| DataStore/preferences | Small settings and preferences | Typed schema, asynchronous access |
| Room/SQLite | Structured relational data | Transactions, indexes, migrations |
| Files | Large blobs/documents | Scoped storage, lifecycle, cleanup |
| Cache directory | Recomputable temporary data | OS may evict; never sole copy of user data |
| Keystore-backed encryption | Key material / cryptographic operations | Key lifecycle and backup semantics |

Choose storage based on query needs, durability, size, consistency, and sensitivity. Avoid using preferences as a database.

## 4. Threading and binder boundaries

Binder calls can cross process boundaries and may block or fail. Avoid synchronous binder/network/disk work on Main. Be aware that callbacks can arrive on different threads depending on API contract. Document and test thread expectations at boundaries.

## 5. Interview scenario

**A screen freezes only on first launch after install.** Trace startup and first-frame work, inspect dependency initialization, class loading, database creation/migration, disk access, binder calls, and network dependency. Move noncritical work after first display and measure cold start on representative hardware.
