package com.odissey.comment_service.report;

import com.odissey.comment_service.comment.CommentResponse;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;

@Component
public class ReportResponseRowMapper implements RowMapper<ReportResponse> {
    @Override
    public ReportResponse mapRow(ResultSet rs, int rowNum) throws SQLException {
        return ReportResponse.builder()
                .id(rs.getInt("id"))
                .commentId(rs.getLong("comment_id"))
                .content(rs.getString("content"))
                .reasonId(rs.getInt("reason_id"))
                .reason(rs.getString("reason"))
                .status(rs.getString("status"))
                .createdAt(rs.getObject("created_at", LocalDateTime.class))
                .updatedAt(rs.getObject("updated_at", LocalDateTime.class))
                .updatedBy(rs.getInt("updated_by") == 0 ? null : rs.getInt("updated_by"))
                .build();
    }
}
