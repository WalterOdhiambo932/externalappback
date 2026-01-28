package com.idcn.Postscapture.CassandraConfig;

import org.springframework.context.annotation.Configuration;
import org.springframework.http.codec.ServerCodecConfigurer;
import org.springframework.web.reactive.config.WebFluxConfigurer;

@Configuration
public class WebFluxConfig implements WebFluxConfigurer {
    @Override
    public void configureHttpMessageCodecs(ServerCodecConfigurer configurer) {
        // This explicitly tells the Multipart reader to allow larger files
        configurer.defaultCodecs().maxInMemorySize(100 * 1024 * 1024); // 50MB
    }
}
