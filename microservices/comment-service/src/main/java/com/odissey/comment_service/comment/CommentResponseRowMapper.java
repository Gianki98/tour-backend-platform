package com.odissey.comment_service.comment;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;

@Component
public class CommentResponseRowMapper implements RowMapper<CommentResponse> {
    @Override
    public CommentResponse mapRow(ResultSet rs, int rowNum) throws SQLException {
        return CommentResponse.builder()
                .id(rs.getLong("id"))
                .content(rs.getString("content"))
                .createdAt(rs.getObject("created_at", LocalDateTime.class))
                .author(rs.getString("name"))
                .build();
    }
}
