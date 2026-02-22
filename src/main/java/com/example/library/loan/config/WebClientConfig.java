package com.example.library.loan.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WebClientConfig {

    @Value("${catalog.service.url:http://localhost:8081/catalog/api/books}")
    private String catalogUrl;

    @Value("${user.service.url:http://localhost:8082/user/api/users}")
    private String userUrl;

    @Bean
    WebClient catalogWebClient() {
        return WebClient.builder().baseUrl(catalogUrl)
                .defaultHeader("Content-Type", MediaType.APPLICATION_JSON_VALUE)
                .build();
    }

    @Bean
    WebClient userWebClient() {
        return WebClient.builder().baseUrl(userUrl)
                .defaultHeader("Content-Type", MediaType.APPLICATION_JSON_VALUE)
                .build();
    }
}
