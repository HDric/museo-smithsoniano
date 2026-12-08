package com.museo.smithsonian.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class BitacoraWebConfig implements WebMvcConfigurer {

    private final BitacoraInterceptor bitacoraInterceptor;

    public BitacoraWebConfig(BitacoraInterceptor bitacoraInterceptor) {
        this.bitacoraInterceptor = bitacoraInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(bitacoraInterceptor)
                .addPathPatterns("/admin/**", "/empleado/**", "/cliente/**");
    }
}
