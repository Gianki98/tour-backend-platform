package com.odissey.payment_service.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestTemplate;

@Configuration
public class PaymentConfiguration {

    private final static String SERVICE_ACCOUNT = "SERVICE_ACCOUNT";

    @Bean
    public RestClient bookingRestClient() {
        return RestClient.builder()
                .baseUrl("http://localhost:9090/bookings")
                .defaultHeader("Accept", "application/json")
                .defaultHeader("X-Auth-Service", SERVICE_ACCOUNT)
                .build();
    }

    @Bean
    public RestClient tourRestClient() {
        return RestClient.builder()
                .baseUrl("http://localhost:9090/tours")
                .defaultHeader("Accept", "application/json")
                .defaultHeader("X-Auth-Service", SERVICE_ACCOUNT)
                .build();
    }

}
