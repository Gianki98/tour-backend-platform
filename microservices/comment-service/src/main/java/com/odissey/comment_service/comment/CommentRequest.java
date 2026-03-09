package com.odissey.comment_service.comment;

import lombok.Getter;

@Getter
public class CommentRequest {

    private int tourId;
    private String content;
}
