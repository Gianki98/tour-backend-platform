package com.odissey.tour_service.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @NoArgsConstructor @AllArgsConstructor
public class TourPriceResponseForPaymentService {

    private float price;
    private String currency;
}
