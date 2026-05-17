package org.clzql.spring_admin.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.ZoneId;
import java.time.ZonedDateTime;

public class TimeUtil {
    public static String convertToMySQLFormat(String iso8601Time) {
        // 解析 ISO 8601 时间
        ZonedDateTime zdt = ZonedDateTime.parse(iso8601Time);
        // 转换为本地时间
        LocalDateTime ldt = zdt.withZoneSameInstant(ZoneId.systemDefault()).toLocalDateTime();
        // 格式化为 MySQL 兼容格式
        return ldt.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }
}
