package com.idcn.Postscapture.SecurityandExtras;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.codec.ServerCodecConfigurer;
import org.springframework.web.reactive.config.CorsRegistry;
import org.springframework.web.reactive.config.ResourceHandlerRegistry;
import org.springframework.web.reactive.config.WebFluxConfigurer;


@Configuration
public class WebConfig implements WebFluxConfigurer {
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // This maps the URL path to your physical disk folder
        registry.addResourceHandler("/media/**")
                .addResourceLocations("file:/Users/woodhiambo/Documents/postvideoandimages/");
    }

@Override
public void addCorsMappings(CorsRegistry registry) {
    // 2. Allow the Android Emulator (and others) to access these resources
    registry.addMapping("/**")
            .allowedOrigins("*") // In production, replace "*" with your specific domain
            .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
            .allowedHeaders("*");
}

    @Override
    public void configureHttpMessageCodecs(ServerCodecConfigurer configurer) {
        // This explicitly sets the memory limit for all incoming data buffers
        configurer.defaultCodecs().maxInMemorySize(50 * 1024 * 1024); // 50MB
    }
}