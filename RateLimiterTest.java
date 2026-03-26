import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;

public class RateLimiterTest {
    public static void main(String[] args) throws InterruptedException {
        int totalThreads = 100;
        int maxConcurrentRequests = 10;

        RequestRateLimiter rateLimiter = new RequestRateLimiter(maxConcurrentRequests);

        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(totalThreads);

        AtomicInteger allowedCount = new AtomicInteger(0);
        AtomicInteger rejectedCount = new AtomicInteger(0);

        for (int i = 0; i < totalThreads; i++) {
            new Thread(() -> {
                try {
                    startLatch.await();

                    if (rateLimiter.allowRequest()) {
                        allowedCount.incrementAndGet();

                        Thread.sleep(100);

                        rateLimiter.completeRequest();
                    } else {
                        rejectedCount.incrementAndGet();
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    doneLatch.countDown();
                }
            }).start();
        }

        System.out.println("Starting all threads...");
        startLatch.countDown();
        doneLatch.await();

        System.out.println("Allowed requests: " + allowedCount.get());
        System.out.println("Rejected requests: " + rejectedCount.get());
        System.out.println("Available permits after completion: " + rateLimiter.availableSlots());
    }
}