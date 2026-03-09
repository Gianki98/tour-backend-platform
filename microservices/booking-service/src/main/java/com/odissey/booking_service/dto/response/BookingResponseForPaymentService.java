package com.odissey.booking_service.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @NoArgsConstructor @AllArgsConstructor
public class BookingResponseForPaymentService {

    private int customerId;
    private int tourId;
}
