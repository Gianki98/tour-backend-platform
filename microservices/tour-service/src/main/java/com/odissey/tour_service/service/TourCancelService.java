package com.odissey.tour_service.service;

import lombok.RequiredArgsConstructor;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TourCancelService {

    private final RestClient bookingRestClient;
    private final RestClient paymentRestClient;

    // 1.
    // METODO CHE RICHIAMI BOOKING-SERVICE PER VEDERE SE CI SONO PRENOTAZIONI PER IL TOUR CANCELLATO
    // SE CI SONO CAMBIARE IL FLAG canceled A TRUE.
    public void cancelBookingsAndRefundPayments(List<Integer> tourIds){
        List<String> bookingCodes = new ArrayList<>();
        bookingCodes = bookingRestClient.get()
                .uri(uriBuilder -> uriBuilder
                        //.path("/tuo-endpoint") // aggiungi il path se necessario
                        .queryParam("tourIds", (List<Integer>) tourIds) // Converte l'array in parametri multipli
                        .build())
                .retrieve()
                .body(new ParameterizedTypeReference<List<String>>() {});
        if(bookingCodes.size() > 0) {
            bookingRestClient.patch()
                    .uri("/cancel")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(bookingCodes) // Converte l'oggetto in JSON
                    .retrieve()
                    .body(Void.class); // Converte la risposta in oggetto
            // 2.
            // SE ABBIAMO TROVATO PRENOTAZIONI, ALLORA DOBBIAMO VERIFICARE SE SONO STATI EFFETTUATI ANCHE PAMENTI
            // DA RIMBORSARE
            paymentRestClient.patch()
                    .uri("/refund")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(bookingCodes) // Converte l'oggetto in JSON
                    .retrieve()
                    .body(Void.class); // Converte la risposta in oggetto
        }

    }


}
