package com.packaging.twin.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 全局跨域配置
 * 该配置类用于解决前后端跨域问题，允许前端应用访问后端API
 */
@Configuration  // 标识这是一个配置类，会被Spring容器自动扫描和管理
public class CorsConfig implements WebMvcConfigurer {  // 实现WebMvcConfigurer接口，用于配置Spring MVC

    @Override  // 重写父类中的addCorsMappings方法，添加跨域配置
    public void addCorsMappings(CorsRegistry registry) {
        // 覆盖所有请求
        registry.addMapping("/**")  // 配置允许跨域的路径，"/**"表示所有路径
                // 允许发送 Cookie
                .allowCredentials(true)  // 允许跨域请求中携带认证信息（如Cookie）
                // 放行哪些域名（必须用 patterns，否则 * 会和 allowCredentials 冲突）
                .allowedOriginPatterns("*")  // 允许所有来源的域名（注意：生产环境应指定具体域名）
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")  // 允许的HTTP方法
                .allowedHeaders("*")  // 允许所有的请求头
                .exposedHeaders("*");  // 暴露给客户端的响应头
    }
}
