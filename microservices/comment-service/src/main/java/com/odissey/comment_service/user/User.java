package com.odissey.comment_service.user;

import lombok.*;

import java.time.LocalDate;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @ToString
@Builder @EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class User {

    private Integer id;
    private String name;
    private LocalDate bannedUntil; // se null, il customer può scrivere commenti, altrimenti non li può scrivere fino alla data indicata
    private int penalties;  // rappresenta la somma delle penalità (di default è 0)
}
