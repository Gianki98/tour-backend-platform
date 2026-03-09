package com.odissey.comment_service.report;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import java.sql.ResultSet;
import java.sql.SQLException;

@Component
public class ReasonResponseRowMapper implements RowMapper<ReasonResponse> {

    @Override
    public ReasonResponse mapRow(ResultSet rs, int rowNum) throws SQLException {
        return ReasonResponse.builder()
                .id(rs.getInt("id")) // "id" è il nome della colonna sul database
                .reason(rs.getString("reason"))
                .severity(rs.getInt("severity"))
                .build();
    }
}
