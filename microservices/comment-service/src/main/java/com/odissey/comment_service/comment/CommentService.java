package com.odissey.comment_service.comment;

import com.odissey.comment_service.commons.PaginatedResponse;
import com.odissey.comment_service.exception.ErrMsg;
import com.odissey.comment_service.exception.Exception403;
import com.odissey.comment_service.user.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service @Slf4j
@RequiredArgsConstructor
public class CommentService {

    private final CommentRepository commentRepository;
    private final UserRepository userRepository;

    public CommentResponse create(CommentRequest request, int userId){
        LocalDate bannedUntil = userRepository.isBanned(userId);
        if(bannedUntil != null && (bannedUntil.isAfter(LocalDate.now()) || bannedUntil.isEqual(LocalDate.now())))
            throw new Exception403(ErrMsg.BANNED_UNTIL+bannedUntil+" compreso.");
        if(bannedUntil != null && bannedUntil.isBefore(LocalDate.now()))
            userRepository.sban(userId);
        return commentRepository.save(request, userId);
    }

    public PaginatedResponse<CommentResponse> getComments(int tourId, int page, int size, String sortBy, String direction) {
        // validazione della size
        if(size <= 0) size = 10;
        // validazione del nimero di pagina
        if(page < 0) page = 0;
        // validazione dei campi su cui effettuare l'ordinamento
        List<String> allowedColumns = List.of("id", "created_at");
        String sortColumn = allowedColumns.contains(sortBy) ? sortBy : "created_at";
        // validazione direzione
        String sortDir = direction.equalsIgnoreCase("desc") ? "DESC" : "ASC";
        // paginazione risultato
        List<CommentResponse> comments = commentRepository.getComments(tourId, sortColumn, sortDir, page, size);
        int totalElements = commentRepository.getTotalElements(tourId);
        int totalPages = (int) Math.ceil((double) totalElements / size);
        PaginatedResponse<CommentResponse> result = new PaginatedResponse<>(comments, totalPages, totalElements, page);
        return result;
    }
}
