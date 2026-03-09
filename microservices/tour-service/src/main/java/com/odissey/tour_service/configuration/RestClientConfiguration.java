package com.odissey.tour_service.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfiguration {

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
    public RestClient paymentRestClient() {
        return RestClient.builder()
                .baseUrl("http://localhost:9090/payments")
                .defaultHeader("Accept", "application/json")
                .defaultHeader("X-Auth-Service", SERVICE_ACCOUNT)
                .build();
    }

}
