package com.freelance.project.config;

import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.web.reactive.function.client.WebClient;

import io.netty.channel.ChannelOption;
import reactor.netty.http.client.HttpClient;

@Configuration
public class WebClientConfig {

    @Value("${microservices.employee.base-url}")
    private String employeeServiceBaseUrl;

    @Value("${microservices.company.base-url}")
    private String companyServiceBaseUrl;

    @Value("${microservices.finance.base-url}")
    private String financeServiceBaseUrl;

    @Value("${webclient.timeout.connection:5000}")
    private int connectionTimeout;

    @Value("${webclient.timeout.read:10000}")
    private int readTimeout;

    @Bean("employeeWebClient")
    public WebClient employeeWebClient() {
        return createWebClient(employeeServiceBaseUrl);
    }

    @Bean("companyWebClient")
    public WebClient companyWebClient() {
        return createWebClient(companyServiceBaseUrl);
    }

    @Bean("financeWebClient")
    public WebClient financeWebClient() {
        return createWebClient(financeServiceBaseUrl);
    }

    private WebClient createWebClient(String baseUrl) {
        HttpClient httpClient = HttpClient.create()
                .responseTimeout(Duration.ofMillis(readTimeout))
                .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, connectionTimeout);

        return WebClient.builder()
                .baseUrl(baseUrl)
                .clientConnector(new ReactorClientHttpConnector(httpClient))
                .build();
    }
}