import java.util.concurrent.Semaphore;

public class RequestRateLimiter {
    private final Semaphore semaphore;

    public RequestRateLimiter(int maxConcurrentRequests) {
        this.semaphore = new Semaphore(maxConcurrentRequests);
    }

    public boolean allowRequest() {
        return semaphore.tryAcquire();
    }

    public void completeRequest() {
        semaphore.release();
    }

    public int availableSlots() {
        return semaphore.availablePermits();
    }
}