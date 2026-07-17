package com.linxian.config;

import com.linxian.interceptor.AuthInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    private final AuthInterceptor authInterceptor;

    public WebMvcConfig(AuthInterceptor authInterceptor) {
        this.authInterceptor = authInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(authInterceptor)
                .addPathPatterns("/user/profile", "/user/bind", "/user/check",
                        "/favorite/**", "/order/**")
                // B端管理路径（本期新增）
                .addPathPatterns("/admin/**")
                // 排除公开接口
                .excludePathPatterns("/user/register", "/user/login",
                        "/admin/user/login");
    }
}
