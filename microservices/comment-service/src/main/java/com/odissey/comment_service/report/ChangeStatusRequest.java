package com.odissey.comment_service.report;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;

@Getter
public class ChangeStatusRequest {
    @NotNull @Positive
    private int commentId;
    @NotNull @Positive
    private int reasonId;
    @NotBlank @Size(min = 1, max = 1)
    private String status;
}
