package org.clzql.spring_admin.exception;

public class DatabaseConnectionException extends RuntimeException {

    /**
     * 默认构造方法
     */
    public DatabaseConnectionException() {
        super("数据库连接异常");
    }

    /**
     * 带自定义消息的构造方法
     *
     * @param message 异常消息
     */
    public DatabaseConnectionException(String message) {
        super(message);
    }

    /**
     * 带自定义消息和原因的构造方法
     *
     * @param message 异常消息
     * @param cause   原因
     */
    public DatabaseConnectionException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * 带原因的构造方法
     *
     * @param cause 原因
     */
    public DatabaseConnectionException(Throwable cause) {
        super(cause);
    }
}
