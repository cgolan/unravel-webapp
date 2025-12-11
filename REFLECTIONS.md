# Candidate Reflection

## 1. Trade-offs

The main trade-off throughout the exercise was realism vs. complexity. 
For example, in session management I could have introduced a full distributed session store (Redis, etc.), 
but I chose a clean in-memory implementation with a `SessionRepository` abstraction and atomic `ConcurrentHashMap.compute()` usage. 
That keeps the code small and reviewable while still being obviously swappable to a remote store in a real microservice setup. 
Similar thinking applied to memory management: instead of building a fancy LRU cache, 
I implemented a simple, bounded `SessionDataCache` that ties large blobs directly to the session lifecycle 
and enforces a hard cap on entries. It clearly solves the leak without turning the challenge into an infrastructure project.

On the concurrency side, I avoided over-using low-level primitives. 
The original examples used `synchronized` and `wait/notify`.
I deliberately moved to higher-level constructs such as `PriorityBlockingQueue`, `ExecutorService` and `ReentrantLock` 
with a strict lock ordering. 
The trade-off is that the code looks less “academic” but much closer to what I would actually ship in production. 
For the database layer, I chose H2 in-memory instead of MySQL to keep the project self-contained 
but still configured Hikari and added monitoring so that the tuning story is realistic and the behaviour can be observed under load.

## 2. Performance & Resilience

If the system slowed down under load or a dependency misbehaved 
my first step would be to localize where the time is going: application vs. database vs. external service. 
I would start with basic observability: logs, hikari pool stats (active/idle/waiting) and simple timing around critical endpoints. 
If I see high `threadsAwaitingConnection`, then there are bottlenecks on the database. 
At that point I would take thread dumps or a short Java Flight Recorder recording to see if threads are blocked on locks, 
waiting on the pool, or stuck in slow I/O. 
In parallel, I’d check GC and heap usage to rule out memory pressure causing latency spikes.

Stabilization-wise, I’d prioritize three things in order: 
(1) protect the system from cascading failures, 
(2) reduce contention and (3) simplify. 
In practice, that means adding timeouts and maybe basic backoff or circuit-breaker behaviour around slow dependencies, 
tuning pool sizes based on the observed patterns rather than increasing them blindly 
and trimming any heavy work out of hot paths or synchronized sections. 
Only after the system is stable again would I optimize further (e.g. caching more aggressively, 
batching DB operations, or resizing thread pools) based on concrete profiling data instead of guesswork.

## 3. Impact & Value

The technical changes map quite directly to business value because they reduce the risk of outages and unpredictable behaviour. 
A thread-safe session manager that doesn’t create duplicate sessions under race conditions 
which means fewer “mysterious” authentication issues and support tickets. 
Cleaning up the memory leak and bounding the session data cache avoids slow, GC-heavy nodes and unplanned restarts, 
which translates into better uptime and more predictable latency for users. 
The priority-based producer–consumer system ensures that critical tasks can be processed ahead of less important ones, 
which is exactly what you want for things like security events, notifications, or high-value workflows.

On the database side, using Hikari with explicit monitoring of active/idle/waiting connections allows us 
to keep the system responsive under load without oversizing the pool and stressing the database. 
That reduces incidents where users click and wait, or see intermittent 5xx errors because all connections are exhausted. 
Overall, the design choices are meant to keep the service boring and predictable from a user’s point of view: 
log in, get a response quickly and not be surprised by random failures caused by concurrency bugs, deadlocks, or resource leaks.

## 4. AI Usage

Yes, I did use AI assistance, it would be naive not to.
I treated it as a senior pair-programmer to explore design options :

1. How to structure the priority queue;
2. Analyze any edge cases; 
3. Sanity-check concurrency solutions and trade-offs 
4. Predict scalability and possible bottlenecks 
5. Write unit tests skeleton 
6. Write README file
7. Help drafting my reflections for a more streamlined conclusion and reduce the gap between technical jargon and business domain



## 5. Measurability & Customer Focus

If this system went live, I would track a mix of technical and user-facing metrics. 
On the technical side: request latency (p50/p95/p99) for the main endpoints, 
error rates (4xx/5xx), Hikari pool metrics (active, idle, waiting, timeout count), 
thread pool queue sizes, memory usage and GC pauses. 
For sessions specifically, I’d monitor the number of active sessions and the size/footprint of the cache 
to ensure it stays within expected bounds. These signals tell me whether the system is healthy under real traffic 
and whether any of the concurrency or resource-management choices are causing trouble.

From a user and business perspective, I’d look at things like successful login rate vs. failed/timeout attempts, 
time-to-first-byte on critical flows and how often users encounter transient errors that require retries. 
Over time, I’d correlate backend metrics with product KPIs such as completion of key flows, 
retention around features that depend on this backend and support ticket volume related to “it’s slow” or “it’s not responding.” 
The goal is to ensure the system is not only technically correct, but also quietly supporting a smooth, 
low-friction experience for the people using it.
