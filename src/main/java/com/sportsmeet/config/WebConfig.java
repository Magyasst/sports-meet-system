package com.sportsmeet.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    /**
     * 全局跨域配置
     */
    @Bean
    public CorsFilter corsFilter() {
        // 1. 创建 CORS 配置对象
        CorsConfiguration config = new CorsConfiguration();
        // 允许跨域的源（前端地址，* 表示允许所有，生产环境建议指定具体地址）
        config.addAllowedOriginPattern("*");
        // 允许跨域的请求头
        config.addAllowedHeader("*");
        // 允许跨域的请求方法（GET、POST、PUT、DELETE 等）
        config.addAllowedMethod("*");
        // 允许携带 Cookie（如果需要前后端共享 Cookie，需设置为 true）
        config.setAllowCredentials(true);
        // 预检请求的缓存时间（单位：秒），减少预检请求次数
        config.setMaxAge(3600L);

        // 2. 配置 CORS 源地址映射
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        // 对所有接口生效
        source.registerCorsConfiguration("/**", config);

        // 3. 返回 CORS 过滤器
        return new CorsFilter(source);
    }
}