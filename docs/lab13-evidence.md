# Lab 13 — Evidence

Endpoint delay: 300 ms. Load: oha -n 2000 -c 200 (after warm-up -n 500 -c 50).

| Configuration | Concurrency | req/s | p50, ms | p99, ms | Errors |
|---|---|---|---|---|---|
| MVC, platform threads (pool 20) | 200 | 65.87 | 3023.8 | 3688.6 | 0 |
| MVC, virtual threads | 200 | 587.91 | 304.5 | 823.7 | 0 |
| WebFlux, Mono.delay | 200 | 645.24 | 303.0 | 333.4 | 0 |
| WebFlux, Thread.sleep on event loop | 200 | 39.17 | 4529.7 | 25068.3 | 0 |
| WebFlux, sleep on boundedElastic | 200 | 313.43 | 595.3 | 1504.6 | 0 |

## Ceiling computed in Task 4

Platform threads: server.tomcat.threads.max = 20, delay = 0.3 s
Ceiling = threads / delay = 20 / 0.3 = 66.7 req/s. Measured: 65.87 req/s (98.8% of the ceiling).

## Explanation (Little's law: L = λ × W)

1. Little's law says L = λ × W, so with a fixed 300 ms wait the throughput is limited to λ = L / W, where L is how many requests can wait at the same time.
2. With 20 platform threads L = 20, so λ = 20 / 0.3 = 66.7 req/s; we measured 65.87 req/s, and the other 180 connections queued, so W grew to 200 / 66.7 ≈ 3.0 s, which matches the p50 of 3023.8 ms.
3. With virtual threads a sleeping request no longer holds a platform thread, so L is limited only by the 200 client connections: 200 / 0.3 = 666.7 req/s, and we measured 587.91 req/s with a p50 of 304.5 ms, almost the delay itself.
4. WebFlux with Mono.delay holds no thread at all while waiting, so L is again the 200 connections and it reached 645.24 req/s (97% of 666.7) with the tightest p99 of 333.4 ms.
5. Blocking code is only as fast as the number of threads it may block: on the 12 event-loop threads L = 12 gives 12 / 0.3 = 40 req/s (measured 39.17), and on boundedElastic L = 120 gives 400 req/s (measured 313.43).