package com.odissey.comment_service.comment;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;

@Component
public class CommentRowMapper implements RowMapper<Comment> {
    @Override
    public Comment mapRow(ResultSet rs, int rowNum) throws SQLException {
        return Comment.builder()
                .id(rs.getLong("id"))
                .userId(rs.getInt("user_id"))
                .tourId(rs.getInt("tour_id"))
                .content(rs.getString("content"))
                .censored(rs.getBoolean("censored"))
                .createdAt(rs.getObject("created_at", LocalDateTime.class))
                .updatedAt(rs.getObject("updated_at", LocalDateTime.class))
                .updatedBy(rs.getInt("updated_by") == 0 ? null : rs.getInt("updated_by"))
                .build();
    }
}
