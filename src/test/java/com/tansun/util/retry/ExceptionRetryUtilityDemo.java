package com.tansun.util.retry;

import java.io.IOException;
import java.net.SocketTimeoutException;
import java.rmi.RemoteException;
import java.sql.SQLException;
import java.util.concurrent.TimeoutException;

/**
 * 通用异常重试工具类
 * 用于处理由于网络延迟或繁忙服务等临时问题，而可能失败的分布式调用。
 * 使用场景包括网络请求、数据库操作和远程服务调用等，如分布式请求/文件/缓存/mq/DB等。
 * 1. 幂等性: 仅支持在幂等重试的分布式调用上使用。
 * 2. 重试参数: 合理设置重试次数和间隔时间，避免过度重试。不确定的情况下，可以使用默认的重试策略。
 * 3. 异常参数: 请传入可重试异常类型参数，避免传入类似NullPointerException类无须重试的Exception类型。
 * 4. 资源关闭: 对于定制类型的重试方法，使用完 RetryUtility 后，确保调用 shutdown 方法释放线程资源。
 */
public class ExceptionRetryUtilityDemo {
    private static final ExceptionRetryUtility retryUtility = new ExceptionRetryUtility();
    private static final MockOperation mockOperation = new MockOperation();

    public static void main(String[] args) {
        // 重试分布式调用 默认策略最多重试3次, 间隔时间为 1s, 2s, 4s, 最大重试时间为 3s
        try {
            String objectStorageResult = performObjectStorageOperation();
            System.out.println("Object Storage Result: " + objectStorageResult);
        } catch (Exception e) {
            System.err.println("Operation failed: " + e.getMessage());
        } finally {
            retryUtility.shutdown();
        }

        try {
            String redisResult = performRedisOperation();
            System.out.println("Redis Result: " + redisResult);
        } catch (Exception e) {
            System.err.println("Operation failed: " + e.getMessage());
        } finally {
            retryUtility.shutdown();
        }

        try {
            String mqResult = performMQOperation();
            System.out.println("MQ Result: " + mqResult);
        } catch (Exception e) {
            System.err.println("Operation failed: " + e.getMessage());
        } finally {
            retryUtility.shutdown();
        }

        // 重试分布式调用  定制策略：最多重试5次, 间隔时间为 500ms, 1s, 2s, 4s, 8s, 最大重试时间为 3s
        int retryMax = 5;
        long initialInterval = 500L;
        long maxInterval = 3000L;

        try {
            int dbResult = performDBOperation(retryMax, initialInterval, maxInterval);
            System.out.println("DB Result: " + dbResult);
        } catch (Exception e) {
            System.err.println("Operation failed: " + e.getMessage());
        } finally {
            retryUtility.shutdown();
        }

        try {
            String feignResult = performFeignOperation(retryMax, initialInterval, maxInterval);
            System.out.println("Feign Result: " + feignResult);
        } catch (Exception e) {
            System.err.println("Operation failed: " + e.getMessage());
        } finally {
            retryUtility.shutdown();
        }

        try {
            String socketResult = performSocketOperation(retryMax, initialInterval, maxInterval);
            System.out.println("Socket Result: " + socketResult);
        } catch (Exception e) {
            System.err.println("Operation failed: " + e.getMessage());
        } finally {
            retryUtility.shutdown();
        }

    }

    /**
     * 模拟分布式对象存储调用
     * @return
     * @throws Exception
     */
    private static String performObjectStorageOperation() throws Exception {
        return retryUtility.retryWithExponentialBackoff(
                input -> {
                    try {
                        return mockOperation.accessObjectStorage("myBucket", "myObjectKey", 500);
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                },
                null, // input 参数，在此示例中未使用
                IOException.class
        );
    }

    /**
     * 模拟 Redis 调用
     * @return
     * @throws Exception
     */
    private static String performRedisOperation() throws Exception {
        return retryUtility.retryWithExponentialBackoff(
                input -> {
                    try {
                        return mockOperation.accessRedis("myKey", "myValue", 3);
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                },
                null, // input 参数，在此示例中未使用
                Exception.class
        );
    }

    /**
     * 模拟 MQ 调用
     * @return
     * @throws Exception
     */
    private static String performMQOperation() throws Exception {
        return retryUtility.retryWithExponentialBackoff(
                input -> {
                    try {
                        return mockOperation.sendMessageToQueue("myQueue", "myMessage");
                    } catch (TimeoutException e) {
                        throw new RuntimeException(e);
                    }
                },
                null, // input 参数，在此示例中未使用
                TimeoutException.class
        );
    }

    /**
     * 模拟数据库调用
     * @param retryMax
     * @param initialInterval
     * @param maxInterval
     * @return
     * @throws Exception
     */
    private static int performDBOperation(int retryMax, long initialInterval, long maxInterval) throws Exception {
        return retryUtility.retryWithExponentialBackoff(
                input -> {
                    try {
                        return mockOperation.queryDatabase("SELECT * FROM myTable", "myUser");
                    } catch (SQLException e) {
                        throw new RuntimeException(e);
                    }
                },
                null, // input 参数，在此示例中未使用
                retryMax,
                initialInterval,
                maxInterval,
                SQLException.class
        );
    }

    /**
     * 模拟 Feign 调用
     * @param retryMax
     * @param initialInterval
     * @param maxInterval
     * @return
     * @throws Exception
     */
    private static String performFeignOperation(int retryMax, long initialInterval, long maxInterval) throws Exception {
        return retryUtility.retryWithExponentialBackoff(
                input -> {
                    try {
                        return mockOperation.callRemoteService("http://example.com", 5000);
                    } catch (RemoteException e) {
                        throw new RuntimeException(e);
                    }
                },
                null, // input 参数，在此示例中未使用
                RemoteException.class
        );
    }

    /**
     * 模拟 Socket 调用
     * @param retryMax
     * @param initialInterval
     * @param maxInterval
     * @return
     * @throws Exception
     */
    private static String performSocketOperation(int retryMax, long initialInterval, long maxInterval) throws Exception {
        Params params = new Params("localhost", 8080);
        return retryUtility.retryWithExponentialBackoff(
                input -> {
                    try {
                        return mockOperation.performSocketOperation(params.param1, params.param2, "Hello");
                    } catch (SocketTimeoutException e) {
                        throw new RuntimeException(e);
                    }
                },
                params,
                retryMax,
                initialInterval,
                maxInterval,
                SocketTimeoutException.class
        );
    }

}
