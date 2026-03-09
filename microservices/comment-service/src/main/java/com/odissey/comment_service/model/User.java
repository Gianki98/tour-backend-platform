package com.odissey.comment_service.model;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
@Builder @EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class User {

    private Integer id;
    private String name;
}
