package com.odissey.comment_service.report;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data @NoArgsConstructor @AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class UserPenalty {

    @EqualsAndHashCode.Include
    private int authorId; // autore del commento
    private int penalty;  // penalità
}
