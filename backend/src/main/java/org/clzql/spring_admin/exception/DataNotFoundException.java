package org.clzql.spring_admin.exception;

public class DataNotFoundException extends RuntimeException {

    // 默认构造方法
    public DataNotFoundException() {
        super("未找到数据");
    }

    // 带消息的构造方法
    public DataNotFoundException(String message) {
        super(message);
    }

    // 带消息和原因的构造方法
    public DataNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }

    // 带原因的构造方法
    public DataNotFoundException(Throwable cause) {
        super(cause);
    }
}

