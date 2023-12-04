package com.tansun.service.retry;

import lombok.extern.slf4j.Slf4j;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.SocketTimeoutException;
import java.sql.SQLException;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicInteger;

@Service
@Slf4j
public class SpringMockOperation {
    private static AtomicInteger objectStorageFailCount = new AtomicInteger(0);
    private static AtomicInteger redisFailCount = new AtomicInteger(0);
    private static AtomicInteger mqFailCount = new AtomicInteger(0);

    private static AtomicInteger databaseFailCount = new AtomicInteger(0);

    private static AtomicInteger feignFailCount = new AtomicInteger(0);

    private static AtomicInteger socketFailCount = new AtomicInteger(0);

/**
 * interceptor：Retry interceptor bean name to be applied for retryable method.
 *
 * value：Exception types that are retryable. Synonym for includes(). Defaults to empty (and if excludes is also empty all exceptions are retried).
 *
 * include：Exception types that are retryable. Defaults to empty (and if excludes is also empty all exceptions are retried).
 *
 * exclude：Exception types that are not retryable. Defaults to empty (and if includes is also empty all exceptions are retried).
 *
 * maxAttempts：the maximum number of attempts (including the first failure), defaults to 3
 *
 * stateful: Flag to say that the retry is stateful: i.e. exceptions are re-thrown, but the retry policy is applied with the same policy
 * to subsequent invocations with the same arguments. If false then retryable exceptions are not re-thrown.
 *
 * backoff：The retry waiting policy uses @Backoff by default, the value of the @Backoff is 1000L by default, and we set it to 2000L, and
 * the multiplier (specifying the delay multiplier) is 0 by default, which means that the retry is performed after a fixed pause of 1 second,
 * and if the multiplier is set to 1.5, the first retry is 2 seconds, the second time is 3 seconds, and the third time is 4.5 seconds.
 */


    /**
     * 模拟分布式对象存储调用
     * @param bucketName
     * @param objectKey
     * @return
     * @throws IOException
     */
    @Retryable(value = IOException.class, maxAttempts = 3, backoff = @Backoff(delay = 1000, multiplier = 2))
    public String accessObjectStorage(String bucketName, String objectKey) throws IOException {
        log.info("objectStorageFailCount: " + objectStorageFailCount.incrementAndGet());
        if (Math.random() > 0.5) {
            throw new IOException("Failed to access object storage");
        }
        return "Data from " + bucketName;
    }

    /**
     * 模拟分布式对象存储调用回退方法
     * @Recover 方法通常用于处理不可恢复的错误，提供一种优雅降级的策略。
     * 确保 @Recover 方法的参数类型和数量与 @Retryable 方法相匹配，第一个参数应该是异常类型。
     * @Recover 方法是可选的。如果不提供，重试次数达到最大限制后，原始异常将被抛出。
     * @param e
     * @param bucketName
     * @param objectKey
     * @return
     */
//    @Recover
//    public String recoverAcessObjectStorage(IOException e, String bucketName, String objectKey) {
//        // 在这里处理重试失败的情况
//        return "Default data for " + bucketName + "/" + objectKey;
//    }

    /**
     * 模拟 Redis 调用
     * @param key
     * @param value
     * @return
     * @throws Exception
     */
    @Retryable(value = Exception.class, maxAttempts = 3, backoff = @Backoff(delay = 1000, multiplier = 1.5))
    public String accessRedis(String key, String value) throws Exception {
        log.info("redisFailCount: " + redisFailCount.incrementAndGet());
        if (Math.random() > 0.5) {
            throw new Exception("Failed to access redis");
        }
        return "Redis value for " + key;
    }

    /**
     * 模拟 MQ 调用
     * @param queueName
     * @param message
     * @return
     * @throws TimeoutException
     */
    @Retryable(value = TimeoutException.class, maxAttempts = 3, backoff = @Backoff(delay = 500, multiplier = 2))
    public String sendMessageToQueue(String queueName, String message) throws TimeoutException {
        log.info("mqFailCount: " + mqFailCount.incrementAndGet());
        if (Math.random() > 0.5) {
            throw new TimeoutException("Failed to send message to queue");
        }
        return "Message sent to " + queueName;
    }

    /**
     * 模拟数据库调用
     * @param query
     * @return
     * @throws SQLException
     */
    @Retryable(value = SQLException.class, maxAttempts = 3, stateful = true, backoff = @Backoff(delay = 500, multiplier = 2))
    public int queryDatabase(String query) throws SQLException {
        log.info("databaseFailCount: " + databaseFailCount.incrementAndGet());
        if (Math.random() > 0.5) {
            throw new SQLException("Database query failed");
        }
        return 1; // 模拟返回值
    }

    /**
     * 模拟 Socket 调用
     * @param host
     * @param port
     * @param message
     * @return
     * @throws SocketTimeoutException
     */
    @Retryable(value = SocketTimeoutException.class, maxAttempts = 3, backoff = @Backoff(delay = 500, multiplier = 2))
    public String performSocketOperation(String host, int port, String message) throws SocketTimeoutException {
        log.info("socketFailCount: " + socketFailCount.incrementAndGet());
        if (Math.random() > 0.5) {
            throw new SocketTimeoutException("Socket operation failed");
        }
        return "Response from " + host + ":" + port;
    }
}
