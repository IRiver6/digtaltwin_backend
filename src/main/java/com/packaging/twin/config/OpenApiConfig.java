package com.packaging.twin.config;

import com.github.xiaoymin.knife4j.spring.annotations.EnableKnife4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import springfox.documentation.builders.ApiInfoBuilder;
import springfox.documentation.builders.PathSelectors;
import springfox.documentation.builders.RequestHandlerSelectors;
import springfox.documentation.service.ApiInfo;
import springfox.documentation.spi.DocumentationType;
import springfox.documentation.spring.web.plugins.Docket;

/**
 * OpenApi配置类
 * 用于配置Swagger/Knife4j的API文档生成
 */
@Configuration
@EnableKnife4j
public class OpenApiConfig {

    /**
     * 创建Docket Bean
     * 用于配置Swagger/Knife4j的API文档生成规则
     * @return Docket对象
     */
    @Bean
    public Docket createRestApi() {
        return new Docket(DocumentationType.SWAGGER_2)
                .apiInfo(apiInfo())  // 设置API文档信息
                .select()
                .apis(RequestHandlerSelectors.basePackage("com.packaging.twin.controller"))  // 指定Controller包路径
                .paths(PathSelectors.any())  // 对所有路径进行API文档生成
                .build();
    }

    /**
     * 构建API文档信息
     * @return ApiInfo对象，包含API的基本信息
     */
    private ApiInfo apiInfo() {
        return new ApiInfoBuilder()
                .title("包装生产线数字孪生系统 API")  // 设置API文档标题
                .description("提供设备管理、实时数据、历史查询、报警管理等接口")  // 设置API文档描述
                .version("1.0.0")  // 设置API版本号
                .build();
    }
}