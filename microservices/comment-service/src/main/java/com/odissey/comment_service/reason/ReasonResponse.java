package com.odissey.comment_service.reason;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @NoArgsConstructor @AllArgsConstructor  @Builder
public class ReasonResponse {

    private int id;
    private String reason;
    private int severity;
}
