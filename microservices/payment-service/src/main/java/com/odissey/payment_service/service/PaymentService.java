package com.odissey.payment_service.service;

import com.odissey.payment_service.dto.request.PaymentTotalsResponse;
import com.odissey.payment_service.dto.response.BookingResponse;
import com.odissey.payment_service.dto.response.TourPriceResponse;
import com.odissey.payment_service.entity.Payment;
import com.odissey.payment_service.entity.PaymentType;
import com.odissey.payment_service.exception.ErrMsg;
import com.odissey.payment_service.exception.PaymentException;
import com.odissey.payment_service.repository.PaymentRepository;

import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentService {

    @Value("${app.serviceUser}")
    private int serviceUser;

    private final PaymentRepository paymentRepository;
    private final RestClient bookingRestClient;
    private final RestClient tourRestClient;


    // N.B. chi effettua la chiamata di pagamento e chi paga effettivamente il tour potrebbero non essere la stessa persona
    // Ad es. il customer si reca in agenzia per pagare: l'operatore fa la chiamata, ma è il customer che paga
    public String create(String bookingCode, String paymentType, int createdBy) {
        // chiamata al booking-service per verificare se esiste la prenotazione
        // e, se sì, recuperare customerId, tourId
        BookingResponse bookingResponse = bookingRestClient.get()
                .uri("/{bookingCode}", bookingCode)
                .retrieve()
                .onStatus(status -> status.value() == 404, (request, response) -> {
                    throw new PaymentException(ErrMsg.BOOKING_NOT_FOUND);
                })
                .body(BookingResponse.class);

        // verificare che il tour non sia già stato pagato dal customer
        if(paymentRepository.existsByBookingCodeAndCustomerId(bookingCode, bookingResponse.getCustomerId()))
            throw new PaymentException(ErrMsg.TOUR_ALREADY_PAYED);

        // chiamata al tour-service per recuperare price e currency
        TourPriceResponse tourPriceResponse = tourRestClient.get()
                .uri("/{tourId}", bookingResponse.getTourId())
                .retrieve()
                .onStatus(status -> status.value() == 404, (request, response) -> {
                    throw new PaymentException(ErrMsg.TOUR_NOT_FOUND);
                })
                .body(TourPriceResponse.class);

        Payment payment = new Payment(
                Instant.now().toEpochMilli()+ "-" +bookingResponse.getCustomerId(),
                bookingResponse.getCustomerId(),
                bookingCode,
                tourPriceResponse.getPrice(),
                tourPriceResponse.getCurrency(),
                PaymentType.valueOf(paymentType),
                createdBy
        );
        paymentRepository.save(payment);
        return "Il pagamento è stato effettuato con successo. Buon viaggio!";

    }

    public void cancelPaymentsByBookingCodes(List<String> bookingCodes) {
        paymentRepository.cancelPaymentsByBookingCodes(bookingCodes, LocalDateTime.now(), serviceUser);
    }

    public List<PaymentTotalsResponse> getTotals(Integer tourId, LocalDate start, LocalDate end) {
        // controllo su data
        // se start == null allora la imposto a tre mesi fa
        if(start == null)
            start = LocalDate.now().minusMonths(3);
        if (start.isAfter(end))
            throw new PaymentException(ErrMsg.PAYMENT_ERROR_DATE_RANGE);

        // se tourId != null
        //      -> resClient verso booking-service per avere l'elenco delle prenotazioni relative al tour in oggetto
        List<String> bookingCodes = new ArrayList<>();
        if (tourId != null) {
            List<Integer> tourIds = new ArrayList<>();
            tourIds.add(tourId);
            bookingCodes = bookingRestClient.get()
                    .uri(uriBuilder -> uriBuilder
                            //.path("/tuo-endpoint") // aggiungi il path se necessario
                            .queryParam("tourIds", (List<Integer>) tourIds) // Converte l'array in parametri multipli
                            .build())
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<String>>() {
                    });
        }
        return paymentRepository.getTotals(bookingCodes, start, end);
    }

}
