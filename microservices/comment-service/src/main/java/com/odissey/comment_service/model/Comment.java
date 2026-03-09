package com.odissey.comment_service.model;

import lombok.*;

import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Comment {

    @EqualsAndHashCode.Include
    private Long id;
    private int userId; // autore del commento -> equivalente a createdBy
    private int tourId; // tour al quale il commento si riferisce
    private String content;
    private boolean censored;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private int updatedBy;

}
