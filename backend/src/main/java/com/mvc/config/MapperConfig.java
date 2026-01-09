package com.mvc.config;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Configuration;

@Configuration
@MapperScan(basePackages = {
        "com.mvc.mapper",
        "com.security.auth.mapper"
})
public class MapperConfig {
}