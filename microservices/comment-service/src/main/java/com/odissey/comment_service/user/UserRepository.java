package com.odissey.comment_service.user;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;

@Repository
@RequiredArgsConstructor @Slf4j
public class UserRepository {

    private final UserRowMapper userRowMapper;
    private final JdbcTemplate jdbcTemplate;

    /*
    public User save(User user){
        String sql = "INSERT INTO users (id, name) VALUES (?, ?)";
        jdbcTemplate.update(sql, user.getId(), user.getName());
        return user;
    }
     */

    public void upsert(User user){
        String sqlUpdate = "UPDATE users SET name = ? WHERE id = ?";
        int affectedRows = jdbcTemplate.update(sqlUpdate, user.getName(), user.getId());
        if(affectedRows < 1) {
            String sql = "INSERT INTO users (id, name) VALUES (?, ?)";
            jdbcTemplate.update(sql, user.getId(), user.getName());
            log.info(">>> User "+user.getId()+" inserito");
        } else {
            log.info(">>> User "+user.getId()+" aggiornato");
        }
    }

    public LocalDate isBanned(int userId){
        String sql = "SELECT u.banned_until FROM users u " +
                "WHERE u.id = ?";
        LocalDate bannedUntil = jdbcTemplate.queryForObject(sql, LocalDate.class, userId);
        log.info(">>> banned_until vale: "+bannedUntil);
        return bannedUntil;
    }

    public void sban(int userId){
        String sql = "UPDATE users u SET u.banned_until = NULL, u.penalties = 0 " +
                "WHERE u.id = ?";
        int affectedRows = jdbcTemplate.update(sql, userId);
        if(affectedRows > 0)
            log.info(">>> L'utente "+userId+" si è auto-sbannato il "+LocalDate.now());
    }
}
