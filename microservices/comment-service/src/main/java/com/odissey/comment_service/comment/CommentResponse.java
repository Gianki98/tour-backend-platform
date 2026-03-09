package com.odissey.comment_service.comment;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class CommentResponse {

    private long id;
    private String content;
    private LocalDateTime createdAt;
    private String author;
}
