package org.clzql.spring_admin.config;

import jakarta.servlet.MultipartConfigElement;
import org.springframework.boot.web.servlet.MultipartConfigFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.unit.DataSize;

/**
 * 配置类用于设置文件上传相关配置
 */
@Configuration
public class MultipartConfig {
    /**
     * 创建并配置MultipartConfigElement bean
     * 该bean用于定义文件上传的限制条件，如单个文件和总请求的大小限制
     *
     * @return MultipartConfigElement实例，包含文件上传配置
     */
    @Bean
    public MultipartConfigElement multipartConfigElement() {
        MultipartConfigFactory factory = new MultipartConfigFactory();
        factory.setMaxFileSize(DataSize.ofMegabytes(10)); // 单个文件最大大小
        factory.setMaxRequestSize(DataSize.ofMegabytes(100)); // 总请求最大大小
        return factory.createMultipartConfig();
    }
}