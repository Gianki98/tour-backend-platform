package com.odissey.comment_service.comment;

import com.odissey.comment_service.exception.ErrMsg;
import com.odissey.comment_service.exception.Exception500Update;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;

@Repository
@RequiredArgsConstructor
public class CommentRepository {

    private final JdbcTemplate jdbcTemplate;
    private final CommentResponseRowMapper commentResponseRowMapper;

    public CommentResponse save(CommentRequest commentRequest, int userId){
        try {
            String sql = "INSERT INTO comments (user_id, tour_id, content, censored, created_at) " +
                    "VALUES (?, ?, ?, ?, ?)";

            KeyHolder keyHolder = new GeneratedKeyHolder(); // gestione della PK autoincrement
            LocalDateTime now = LocalDateTime.now();

            jdbcTemplate.update(connection -> {
                PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
                ps.setInt(1, userId);
                ps.setInt(2, commentRequest.getTourId());
                ps.setString(3, commentRequest.getContent());
                ps.setBoolean(4, false);
                ps.setTimestamp(5, Timestamp.valueOf(now)); // Timestamp da java.sql
                return ps;
            }, keyHolder);

            String sqlFindCommentWithAuthor = "SELECT " +
                    "c.id, c.content, c.created_at, u.name " +
                    "FROM comments c " +
                    "INNER JOIN users u ON u.id = c.user_id " +
                    "WHERE c.id = ?";
            List<CommentResponse> commentResponses = jdbcTemplate.query(sqlFindCommentWithAuthor, commentResponseRowMapper, keyHolder.getKey().longValue());

            return commentResponses.getFirst();
        } catch (DataAccessException e){
            throw new Exception500Update(ErrMsg.INSERT_COMMENT_FAILED);
        }
    }

    public List<CommentResponse> getComments(int tourId, String sortColumn, String sortDir, int page, int size){
        int offSet = page * size;
        String sql = String.format("SELECT " +
                "c.id, c.content, c.created_at, u.name " +
                "FROM comments c " +
                "INNER JOIN users u ON u.id = c.user_id " +
                "WHERE c.tour_id = ? AND c.censored = false " +
                "ORDER BY %s %s " +
                "LIMIT ? OFFSET ?", sortColumn, sortDir);
        List<CommentResponse> list = jdbcTemplate.query(sql, commentResponseRowMapper, tourId, size, offSet);
        return list;
    }

    public int getTotalElements(int tourId){
        String sql = "SELECT COUNT(*) FROM comments c WHERE c.tour_id = ?";
        return jdbcTemplate.queryForObject(sql, Integer.class, tourId);
    }
}
