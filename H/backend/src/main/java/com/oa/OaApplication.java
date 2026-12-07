package com.oa;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 轻量化企业协作办公平台 - 后端启动类
 */
@SpringBootApplication
@MapperScan("com.oa.mapper")
public class OaApplication {

    public static void main(String[] args) {
        SpringApplication.run(OaApplication.class, args);
        System.out.println("=== 轻量化企业协作办公平台后端启动成功 ===");
    }
}
