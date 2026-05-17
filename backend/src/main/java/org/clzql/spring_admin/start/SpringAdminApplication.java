package org.clzql.spring_admin.start;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.servlet.ServletComponentScan;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * 1. @MapperScan("org.clzql.spring_admin.mapper")
 * 作用：用于扫描指定包下的MyBatis映射器（Mapper）接口，并将其注册为Spring Bean。
 * 参数："org.clzql.spring_admin.mapper" 指定了需要扫描的包路径。
 * 用途：通常在使用MyBatis作为持久层框架时，需要将所有的Mapper接口扫描并注册为Spring管理的Bean，以便在其他组件中通过依赖注入的方式使用这些Mapper。
 *
 * 2. @SpringBootApplication(scanBasePackages = "org.clzql.spring_admin")
 * 作用：这是一个组合注解，包含了多个Spring Boot的核心注解，用于快速启动一个Spring Boot应用。
 * 组合注解：
 * - @Configuration：将当前类标记为配置类，可以包含@Bean方法。
 * - @EnableAutoConfiguration：启用Spring Boot的自动配置机制，根据类路径中的依赖自动配置Spring应用。
 * - @ComponentScan：扫描指定包及其子包下的组件（如@Component, @Service, @Repository, @Controller等），并将它们注册为Spring Bean。
 * 参数：scanBasePackages = "org.clzql.spring_admin" 指定了需要扫描的包路径，Spring Boot会在这个包及其子包中查找并注册所有标注了上述注解的类。
 *
 * 3. @ServletComponentScan("org.clzql.spring_admin.config")
 * 作用：用于扫描指定包下的Servlet组件（如@WebServlet, @WebFilter, @WebListener等），并将它们注册为Spring管理的Bean。
 * 参数："org.clzql.spring_admin.config" 指定了需要扫描的包路径。
 * 用途：通常在需要自定义Servlet、Filter或Listener时使用，这些组件可以被Spring Boot自动配置和管理。
 */
@MapperScan("org.clzql.spring_admin.mapper")
@SpringBootApplication(scanBasePackages = "org.clzql.spring_admin")
@ServletComponentScan("org.clzql.spring_admin.config")
@EnableTransactionManagement
public class SpringAdminApplication {

    public static void main(String[] args) {
        SpringApplication.run(SpringAdminApplication.class, args);
    }
}
