package com.boe.epd.scp.infrastructure.config.mvc;

import com.boe.epd.scp.infrastructure.interceptor.RequestHeaderInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * mvc配置
 */
@Configuration
public class WebMvcConfig extends WebSecurityConfigurerAdapter implements WebMvcConfigurer {

    @Autowired
    private RequestHeaderInterceptor requestHeaderInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {

        //TODO 过滤wifi设备上报url
        // 自定义拦截器，添加拦截路径和排除拦截路径
        registry.addInterceptor(requestHeaderInterceptor).addPathPatterns("/**")
                .excludePathPatterns("/doc.html", "/webjars/**", "/swagger-resources", "/favicon.ico", "/error","/v2/api-docs"
                        ,"/user/login", "/user/h5Login","/user/validateCode/**", "/user/showValidateCode/**","/wifi/report","/meeting/cards/sync");
    }

    @Override
    protected void configure(HttpSecurity http) throws Exception {
        // 请求全部通过security拦截
        http.authorizeRequests()
            .antMatchers("/**").permitAll()
            .anyRequest().authenticated()
            .and().csrf().disable();
    }
}