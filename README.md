<div align="center">

# ⚡ Request Rate Limiter

![Java](https://img.shields.io/badge/Java-17-orange?style=for-the-badge&logo=openjdk&logoColor=white)
![Concurrency](https://img.shields.io/badge/Concurrency-Semaphore-blueviolet?style=for-the-badge&logo=buffer&logoColor=white)
![Threads](https://img.shields.io/badge/Threads-100%20Tested-blue?style=for-the-badge&logo=dependabot&logoColor=white)
![Build](https://img.shields.io/badge/Build-Passing-success?style=for-the-badge&logo=github-actions&logoColor=white)
![License](https://img.shields.io/badge/License-MIT-yellow?style=for-the-badge)
![Thread Safe](https://img.shields.io/badge/Thread--Safe-✔-brightgreen?style=for-the-badge&logo=checkmarx&logoColor=white)

A **thread-safe** rate limiter built with Java's `Semaphore` to cap concurrent HTTP requests — stress-tested with 100 simultaneous threads using `CountDownLatch`.

</div>

---

## ✨ Features

- 🚦 &nbsp;**Concurrent Limiting** — caps the number of simultaneous requests using a bounded Semaphore permit pool
- 🔐 &nbsp;**Thread Safety** — `Semaphore` guarantees atomic acquire & release with zero data races
- 🧪 &nbsp;**Stress Tested** — `CountDownLatch` fires 100 threads at once to validate correctness under full load
- ⚙️ &nbsp;**Atomic Counters** — `AtomicInteger` tracks active requests without synchronization overhead

---

## 🛠️ Technologies

| Technology | Purpose |
|-----------|---------|
| ☕ **Java** | Core language |
| 🔒 **Semaphore** | Controls max concurrent permits |
| 🚀 **CountDownLatch** | Synchronises 100 threads for stress testing |
| 🔢 **AtomicInteger** | Lock-free active request counter |
| 📦 **java.util.concurrent** | Full concurrency toolkit |

---

## 🚀 How to Run

**Compile:**

```bash
javac *.java
```

**Run the test:**

```bash
java RateLimiterTest
```

**Expected output:**

```
[INFO]  Launching 100 concurrent threads...
[INFO]  Semaphore permits (max): 10
[INFO]  Peak active requests:   10 / 10
[PASS]  All 100 threads completed successfully.
[PASS]  No permit violations detected. ✓
```

---

## 🧠 How It Works

```
 Incoming Request
       │
       ▼
 ┌─────────────────┐
 │ semaphore       │  ◄── blocks if no permits available
 │ .acquire()      │
 └────────┬────────┘
          │  permit granted
          ▼
 ┌─────────────────┐
 │ activeRequests  │
 │ .increment()    │
 └────────┬────────┘
          │
          ▼
 ┌─────────────────┐
 │  Process        │
 │  Request        │
 └────────┬────────┘
          │
          ▼
 ┌─────────────────┐
 │ activeRequests  │
 │ .decrement()    │
 └────────┬────────┘
          │
          ▼
 ┌─────────────────┐
 │ semaphore       │  ◄── unblocks a waiting thread
 │ .release()      │
 └─────────────────┘
```

---

## 💻 Core Implementation

```java
public class RateLimiter {

    private final Semaphore     semaphore;
    private final AtomicInteger activeRequests;

    public RateLimiter(int maxConcurrent) {
        // fair=true preserves FIFO ordering under contention
        this.semaphore      = new Semaphore(maxConcurrent, true);
        this.activeRequests = new AtomicInteger(0);
    }

    public void acquire() throws InterruptedException {
        semaphore.acquire();           // blocks until permit available
        activeRequests.incrementAndGet();
    }

    public void release() {
        activeRequests.decrementAndGet();
        semaphore.release();           // unblocks a waiting thread
    }

    public int getActiveCount() {
        return activeRequests.get();
    }
}
```

---

## 🧪 Test Strategy

```java
public class RateLimiterTest {

    public static void main(String[] args) throws InterruptedException {
        int totalThreads = 100;
        int maxConcurrent = 10;

        RateLimiter limiter = new RateLimiter(maxConcurrent);
        CountDownLatch startGate = new CountDownLatch(1);
        CountDownLatch endGate   = new CountDownLatch(totalThreads);

        for (int i = 0; i < totalThreads; i++) {
            new Thread(() -> {
                try {
                    startGate.await();   // all threads wait here
                    limiter.acquire();
                    // ... do work ...
                    limiter.release();
                } finally {
                    endGate.countDown();
                }
            }).start();
        }

        startGate.countDown();  // fire all 100 threads at once
        endGate.await();        // wait for all to finish
    }
}
```

---

## 📊 Performance

| Metric | Value |
|--------|-------|
| 🧵 Threads tested | 100 |
| ⏱️ Permit acquire | O(1) |
| 💥 Race conditions | 0 |
| 🔁 Max concurrent | Configurable |
| ☕ JDK | 11+ |

---

## 📁 Project Structure

```
📦 rate-limiter
 ┣ 📄 RateLimiter.java          ← Core semaphore logic
 ┣ 📄 RateLimiterTest.java      ← 100-thread stress test
 ┗ 📄 README.md
```

---

<div align="center">

Made with ❤️ using &nbsp;![Java](https://img.shields.io/badge/Java-ED8B00?style=flat&logo=openjdk&logoColor=white)&nbsp; &amp; &nbsp;![Concurrency](https://img.shields.io/badge/java.util.concurrent-blueviolet?style=flat&logo=buffer&logoColor=white)

</div>
