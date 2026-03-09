package com.odissey.comment_service.report;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;

@Getter
public class ReasonRequest {

    @NotBlank
    private String reason;
    @NotNull @Positive
    private int severity;

}
