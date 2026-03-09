package com.odissey.comment_service.report;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class ReportResponse {

    private int id;
    private long commentId;
    private String content;
    private int reasonId;
    private String reason;
    private String status;    //  'O' -> open; 'C' -> closed
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Integer updatedBy;
}
