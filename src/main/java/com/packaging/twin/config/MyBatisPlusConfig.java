package com.packaging.twin.config;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration // 标识该类为配置类，用于定义Spring Bean的配置
@MapperScan("com.packaging.twin.mapper") // 扫描指定包下的Mapper接口，将其注册为Spring Bean
public class MyBatisPlusConfig { // MyBatis-Plus配置类，用于配置MyBatis-Plus的相关功能

    /**
     * 拦截器配置
     * 该方法用于配置MyBatis-Plus的拦截器，主要添加分页插件

 *
     * @return 返回配置好的MybatisPlusInterceptor实例
     */
    @Bean // 将该方法返回的对象注册为Spring Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() { // 定义MybatisPlusInterceptor Bean，用于配置MyBatis-Plus的拦截器
    // 创建MybatisPlusInterceptor实例，用于添加各种内部拦截器
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        // 分页插件，指定数据库类型为MySQL
        interceptor.addInnerInterceptor(new PaginationInnerInterceptor(DbType.MYSQL));
        return interceptor; // 返回配置好的拦截器实例
    }
}