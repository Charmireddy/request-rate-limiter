# Request Rate Limiter (Java)

## Overview
This project implements a thread-safe rate limiter using Semaphore in Java.

## Features
- Limits concurrent requests
- Uses Semaphore for thread safety
- Tested with 100 concurrent threads using CountDownLatch

## Technologies
- Java
- Concurrency (Semaphore, CountDownLatch, AtomicInteger)

## How to Run
```bash
javac *.java
java RateLimiterTest
