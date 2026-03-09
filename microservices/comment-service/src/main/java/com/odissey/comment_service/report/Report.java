package com.odissey.comment_service.report;

import lombok.*;

import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Report {

    @EqualsAndHashCode.Include
    private int id;
    private long commentId; // commento segnalato
    private int reporter;   // user che segnala il commento (created_by)
    private int reasonId;   // motivazione della segnalazione
    private String status;    // stato di avanzamento della segnalazione 'O' -> open; 'C' -> closed
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Integer updatedBy;

}
