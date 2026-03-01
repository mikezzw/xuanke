package com.smartcampus.api.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SpringDocConfig {
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("智能校园身份认证与选课系统 API")
                        .version("1.0.0")
                        .description("高校级一站式校园服务系统，实现统一身份认证、选课排课、成绩管理、高并发选课防超选等核心能力"));
    }
}