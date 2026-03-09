package com.odissey.comment_service.report;

import com.odissey.comment_service.commons.PaginatedResponse;
import com.odissey.comment_service.exception.ErrMsg;
import com.odissey.comment_service.exception.Exception404;
import com.odissey.comment_service.exception.Exception409;
import com.odissey.comment_service.exception.Exception500Update;
import com.odissey.comment_service.reason.ReasonResponse;
import com.odissey.comment_service.reason.ReasonResponseRowMapper;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Repository
@Slf4j @RequiredArgsConstructor
public class ReportRepository {

    private final JdbcTemplate jdbcTemplate;
    private final ReportResponseRowMapper reportResponseRowMapper;
    private final ReasonResponseRowMapper reasonResponseRowMapper;

    @Value("${app.banTheshold}")
    private int banTheshold;
    @Value("${app.defaultBanInDays}")
    private long defaultBanInDays;
    @Value("${app.permabanInCentury}")
    private int permabanInCentury;

    public ReportResponse save(ReportRequest request, int reporter){
        try{
            // verifica se il segnalante coincide con l'autore del commento segnalato
            isSameUser(reporter, request.getCommentId());

            // insert del report
            String sql = "INSERT INTO reports " +
                    "(comment_id, reporter, reason_id, status, created_at) " +
                    "VALUES (?, ?, ?, ?, ?)";
            KeyHolder keyHolder = new GeneratedKeyHolder(); // gestione della PK autoincrement
            LocalDateTime now = LocalDateTime.now();
            jdbcTemplate.update(connection -> {
                PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
                ps.setLong(1, request.getCommentId());
                ps.setInt(2, reporter);
                ps.setInt(3, request.getReasonId());
                ps.setString(4, "O");
                ps.setTimestamp(5, Timestamp.valueOf(now)); // Timestamp da java.sql
                return ps;
            }, keyHolder);

            // response sotto forma di ReportResponse
            return getReportById(keyHolder.getKey().intValue());

        } catch(DuplicateKeyException e) {
            log.error(">>> Errore di violazione vincolo unicità: {}", e.getMessage());
            throw new Exception409(ErrMsg.ERROR_DUPLICATE_REPORT);
        } catch(DataAccessException e){
            log.error(">>> Errore nell'inserimento del report: {}", e.getMessage());
            throw new Exception500Update(ErrMsg.ERROR_CREATE_REPORT);
        }


    }

    protected ReportResponse getReportById(int id){
        String sqlGetReport = "SELECT " +
                "r.id, " +
                "r.comment_id, " +
                "c.content, " +
                "r.reason_id, " +
                "re.reason, " +
                "r.status, " +
                "r.created_at, r.updated_at, r.updated_by " +
                "FROM reports r " +
                "INNER JOIN comments c ON c.id = r.comment_id " +
                "INNER JOIN reasons re ON re.id = r.reason_id " +
                "WHERE r.id = ?";
        List<ReportResponse> reportResponses = jdbcTemplate.query(sqlGetReport, reportResponseRowMapper, id);
        return reportResponses.getFirst();
    }


    protected void isSameUser(int reporter, long commentId){
        try {
            String sql = "SELECT c.user_id FROM comments c WHERE c.id = ?";
            Integer author = jdbcTemplate.queryForObject(sql, Integer.class, commentId);
            if (author != null && author == reporter)
                throw new Exception409(ErrMsg.SAME_USER);
        } catch (EmptyResultDataAccessException e) {
            log.error(">>> Nessun autore trovato per il commento "+commentId+". Il commento con quell'id potrebbe non esistere.");
            throw new Exception404(ErrMsg.AUTHOR_NOT_FOUND);
        }
    }

    public List<ReportResponse> getReports(String status, int page, int size) {
        int offSet = page * size;
        String sql = "SELECT " +
                "r.id, " +
                "r.comment_id, " +
                "c.content, " +
                "r.reason_id, " +
                "re.reason, " +
                "r.status, " +
                "r.created_at, r.updated_at, r.updated_by " +
                "FROM reports r " +
                "INNER JOIN comments c ON c.id = r.comment_id " +
                "INNER JOIN reasons re ON re.id = r.reason_id " +
                "WHERE r.status = ? " +
                "GROUP BY r.id, r.comment_id, c.content, r.reason_id, re.reason, r.status, r.created_at, r.updated_at, r.updated_by " + // MySql - > sql_mode=only_full_group_by
                "ORDER BY MAX(re.severity) OVER (PARTITION BY r.comment_id) DESC, re.severity DESC, r.comment_id ASC, r.created_at ASC " +
                "LIMIT ? OFFSET ?";
        List<ReportResponse> reportResponses = jdbcTemplate.query(sql, reportResponseRowMapper, status, size, offSet);
        return reportResponses;
    }

    public int getTotalElementsByStatus(String status){
        String sql = "SELECT COUNT(*) FROM reports r WHERE r.status = ?";
        return jdbcTemplate.queryForObject(sql, Integer.class, status);
    }

    public void changeReportStatus(int commentId, int reasonId, String status, int updatedBy) {
        // aggiorno le segnalazioni
        try {
            LocalDateTime now = LocalDateTime.now();
            String updateSql = "UPDATE reports r " +
                    "SET r.reason_id = ?, " +
                    "r.status = ?, " +
                    "r.updated_by = ?, " +
                    "r.updated_at = ? " +
                    "WHERE r.comment_id = ?";
            int affectedRows = jdbcTemplate.update(updateSql, reasonId, status, updatedBy, now, commentId);
            log.info(">>> E' stato cambiato lo stato a {} segnalazioni", affectedRows);

            // se effettivamente è stato eseguito un update allora procedo
            // altrimenti significa che non è stato segnalato nessun commento conquell'id
            if(affectedRows > 0) {
                // recupero la severity della reason selezionata dall'admin
                ReasonResponse reason = getReason(reasonId);

                // se la reason selezionata porta a penalty, aggiorno lo stato dello user
                if (reason != null && reason.getSeverity() > 0) {
                    Integer userId = getCommentAuthor(commentId);
                    updateUserPenalties(userId, reason, banTheshold, defaultBanInDays);
                }
            }
        } catch (DataAccessException e){
            log.error(">>> Errore nell'aggiornamento delle segnalazioni: "+e.getMessage());
            throw new Exception500Update(ErrMsg.REPORTS_UPDATE_FAILED);
        }

    }

    private ReasonResponse getReason(int reasonId){
        String sql = "SELECT * FROM reasons r WHERE r.id = ?";
        List<ReasonResponse> reasons = jdbcTemplate.query(sql, reasonResponseRowMapper, reasonId);
        return reasons.getFirst();
    }

    private Integer getCommentAuthor(int commentId){
        String sql = "SELECT c.user_id FROM comments c WHERE c.id = ?";
        Integer userId = jdbcTemplate.queryForObject(sql, Integer.class, commentId);
        return userId;
    }

    private void updateUserPenalties(Integer userId, ReasonResponse reason, int banTheshold, long defaultBanInDays){
        LocalDate bannedUntil;
        if(reason.getReason().equalsIgnoreCase("PERMABAN"))
            bannedUntil = LocalDate.now().plus(permabanInCentury, ChronoUnit.CENTURIES);
        else
            bannedUntil = LocalDate.now().plusDays(defaultBanInDays);
        String sql = "UPDATE users u " +
                "SET " +
                "    u.banned_until = " +
                "        CASE " +
                "            WHEN u.penalties < ? " +
                "                 AND (u.penalties + ?) >= ? " +
                "            THEN ? " +
                "            ELSE u.banned_until " +
                "        END, " +
                "    u.penalties = " +
                "        CASE " +
                "            WHEN u.penalties < ? " +
                "            THEN u.penalties + ? " +
                "            ELSE u.penalties " +
                "        END " +
                "WHERE u.id = ?";
        int affectedRows = jdbcTemplate.update(sql, banTheshold, reason.getSeverity(), banTheshold, bannedUntil, banTheshold, reason.getSeverity(), userId);
        log.info(">>> User {} aggiornato", userId);
    }
}

