package com.idcn.Postscapture.SecurityandExtras;
import org.springframework.context.annotation.Configuration;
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
}

