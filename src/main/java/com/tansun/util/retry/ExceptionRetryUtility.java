package com.tansun.util.retry;

import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;

/**
 * Utility class to retry a Callable with exponential backoff
 *  The RetryUtility class is a general-purpose retry mechanism tool,
 *  primarily used for handling operations that may fail due to temporary
 *  issues such as network latency or busy services. It is suitable for
 *  a variety of scenarios requiring retry logic, such as network requests,
 *  database operations, and remote service invocations.
 *
 *  Usage Considerations
 *  Idempotency: Use only for operations where retries do not cause side effects.
 *  Retry Parameters: Set retry counts and intervals reasonably to avoid excessive retries.
 *  Exception Handling: Properly handle retryable and non-retryable exceptions.
 *  Resource Management: Ensure to call the shutdown method to release thread resources after using RetryUtility.
 */
public class ExceptionRetryUtility {

    private ScheduledExecutorService scheduler;
    private boolean isDefaultScheduler = false;

    /**
     * Default constructor that initializes a single-thread scheduler
     */
    public ExceptionRetryUtility() {
        // Default constructor that initializes a single-thread scheduler
        this(1);
        this.isDefaultScheduler = true;
    }

    /**
     * Initialize a RetryUtility with a single thread
     *
     * @param threadPoolSize
     */
    public ExceptionRetryUtility(int threadPoolSize) {
        // Initialize a ScheduledExecutorService with the given thread pool size
        this.scheduler = Executors.newScheduledThreadPool(threadPoolSize);
    }

    /**
     * Ensure that the scheduler is initialized
     */
    private void ensureScheduler() {
        if (this.scheduler == null || this.scheduler.isShutdown()) {
            this.scheduler = Executors.newScheduledThreadPool(1);
            this.isDefaultScheduler = true;
        }
    }

    /**
     * Shutdown the scheduler if it is the default scheduler
     */
    private void shutdownIfNeeded() {
        if (this.isDefaultScheduler && this.scheduler != null && !this.scheduler.isShutdown()) {
            this.shutdown();
        }
    }

    /**
     * Shutdown the scheduler
     */
    public void shutdown() {
        // Gracefully shutdown the scheduler
        scheduler.shutdown();
        try {
            if (!scheduler.awaitTermination(60, TimeUnit.SECONDS)) {
                // Force shutdown if the scheduler did not terminate in the given time
                scheduler.shutdownNow();
            }
        } catch (InterruptedException e) {
            // Interrupt current thread if interrupted while waiting
            scheduler.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Retry a Callable with exponential backoff and custom parameters
     * @param operation
     * @param input
     * @param retryMax
     * @param initialInterval
     * @param maxInterval
     * @param retryOnException
     * @return
     * @param <T>
     * @param <R>
     * @throws Exception
     */

    public <T, R> R retryWithExponentialBackoff(Function<T, R> operation, T input, int retryMax, long initialInterval, long maxInterval, Class<? extends Exception> retryOnException) throws Exception {
        ensureScheduler();
        try {
            CompletableFuture<R> future = new CompletableFuture<>();
            long currentInterval = initialInterval;

            for (int retryCount = 0; retryCount <= retryMax; retryCount++) {
                try {
                    if (retryCount > 0) {
                        TimeUnit.MILLISECONDS.sleep(currentInterval);
                        currentInterval = Math.min(currentInterval * 2, maxInterval);
                    }
                    R result = operation.apply(input);
                    future.complete(result);
                    break;
                } catch (Exception ex) {
                    if (!retryOnException.isInstance(ex) || retryCount == retryMax) {
                        future.completeExceptionally(ex);
                        break;
                    }
                }
            }

            return future.get();
        } finally {
            shutdownIfNeeded();
        }
    }


    /**
     * Retry a Callable with exponential backoff and default parameters
     * @param operation
     * @param input
     * @param retryOnException
     * @return
     * @param <T>
     * @param <R>
     * @throws Exception
     */
    public <T, R> R retryWithExponentialBackoff(Function<T, R> operation, T input, Class<? extends Exception> retryOnException) throws Exception {
        return retryWithExponentialBackoff(operation, input, 3, 1000L, 3000L, retryOnException);
    }
}
