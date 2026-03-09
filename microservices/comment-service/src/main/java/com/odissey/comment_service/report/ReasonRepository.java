package com.odissey.comment_service.report;

import com.odissey.comment_service.exception.Exception500Update;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

@Repository
@RequiredArgsConstructor @Slf4j
public class ReasonRepository {

    private final JdbcTemplate jdbcTemplate;
    private final ReasonResponseRowMapper reasonResponseRowMapper;

    public void insert(ReasonRequest request){
        try {
            String sql = "INSERT INTO reasons (reason, severity) VALUES(?, ?)";
            String reason = request.getReason().trim().toUpperCase();
            int severity = request.getSeverity();
            int affectedRows = jdbcTemplate.update(sql, reason, severity);
            if (affectedRows > 0)
                log.info(">>> Reason {} con gravità {} inserita con successo.", reason, severity);
        } catch(DataAccessException e){
            log.error(">>> Errore nell'inserimento della reason {}: {}", request.getReason(), e.getMessage());
        }
    }

    public int existsByReason(String reason){
        String sql = "SELECT COUNT(r.reason) FROM reasons r WHERE r.reason = ?";
        int result = jdbcTemplate.queryForObject(sql, Integer.class, reason);
        return result;
    }

    public int existsReasonElsewhere(String reason, int reasonId){
        String sql = "SELECT COUNT(r.reason) FROM reasons r WHERE r.reason = ? AND NOT r.id = ?";
        int result = jdbcTemplate.queryForObject(sql, Integer.class, reason, reasonId);
        return result;
    }

    public void update(String newReason, int severity, int id){
        try {
            String sql = "UPDATE reasons r SET r.reason = ?, r.severity = ? WHERE r.id = ?";
            int affectedRows = jdbcTemplate.update(sql, newReason, severity, id);
            if (affectedRows == 0)
                log.info(">>> Nessun record aggiornato per id " + id);
        } catch(DataAccessException e){
            log.error(">>> Errore nell'aggiornamento della reason {}: {}", id, e.getMessage());
        }
    }

    public List<ReasonResponse> findAll(){
        try{
            String sql = "SELECT r.id, r.reason, r.severity FROM reasons r ORDER BY r.reason";
            List<ReasonResponse> list = jdbcTemplate.query(sql, reasonResponseRowMapper);
            return list;
        } catch(DataAccessException e){
            log.error(">>> Impossibile creare la lista di motivazioni");
            return new ArrayList<ReasonResponse>();
        }

    }
}
