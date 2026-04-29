package com.schulte;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 舒尔特方格训练应用启动类
 * 
 * @SpringBootApplication 是Spring Boot的核心注解
 * - @Configuration: 标记为配置类
 * - @EnableAutoConfiguration: 启用自动配置
 * - @ComponentScan: 扫描组件
 * 
 * @MapperScan: 扫描MyBatis Mapper接口
 */
@SpringBootApplication
@MapperScan("com.schulte.mapper")
public class SchulteApplication {
    
    public static void main(String[] args) {
        // 启动Spring Boot应用
        SpringApplication.run(SchulteApplication.class, args);
    }
}
