package com.tansun.util.retry;

import java.io.IOException;
import java.net.SocketTimeoutException;
import java.rmi.RemoteException;
import java.sql.SQLException;
import java.util.concurrent.TimeoutException;

public class MockOperation {

    // 模拟分布式对象存储调用
    public String accessObjectStorage(String bucketName, String objectKey, int timeout) throws IOException {
        if (Math.random() > 0.5) {
            throw new IOException("Failed to access object storage");
        }
        return "Data from " + bucketName;
    }

    // 模拟 Redis 调用
    public String accessRedis(String key, String value, int retryCount) throws Exception {
        if (Math.random() > 0.5) {
            throw new Exception("Failed to access object storage");
        }
        return "Redis value for " + key;
    }

    // 模拟 MQ 调用
    public String sendMessageToQueue(String queueName, String message) throws TimeoutException {
        if (Math.random() > 0.5) {
            throw new TimeoutException("Failed to send message to queue");
        }
        return "Message sent to " + queueName;
    }

    // 模拟数据库调用
    public int queryDatabase(String query, String user) throws SQLException {
        if (Math.random() > 0.5) {
            throw new SQLException("Database query failed");
        }
        return 42; // 模拟返回值
    }

    // 模拟 Feign 调用
    public String callRemoteService(String url, int timeout) throws RemoteException {
        if (Math.random() > 0.5) {
            throw new RemoteException("Remote service failed");
        }
        return "Response from " + url;
    }

    // 模拟 Socket 调用
    public String performSocketOperation(String host, int port, String message) throws SocketTimeoutException {
        if (Math.random() > 0.5) {
            throw new SocketTimeoutException("Socket operation failed");
        }
        return "Response from " + host + ":" + port;
    }
}

