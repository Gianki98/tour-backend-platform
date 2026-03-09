package com.odissey.comment_service.reason;

import lombok.*;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Reason {

    @EqualsAndHashCode.Include
    private int id;
    private String reason;  // motivazione della segnalazione
    private int severity;   // penalità
}
