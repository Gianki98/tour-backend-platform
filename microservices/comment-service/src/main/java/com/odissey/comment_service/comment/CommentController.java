package com.odissey.comment_service.comment;

import com.odissey.comment_service.commons.PaginatedResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/comments")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    @PostMapping
    public ResponseEntity<CommentResponse> create(
            @RequestBody @Valid CommentRequest request,
            @RequestHeader("X-User-Id") int userId){
        return ResponseEntity.status(HttpStatus.CREATED).body(commentService.create(request, userId));
    }

    @GetMapping("/public/{tourId}")
    public ResponseEntity<PaginatedResponse<CommentResponse>> getComments(
            @PathVariable @Positive int tourId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "6") int size,
            @RequestParam(defaultValue = "created_at") String sortBy,
            @RequestParam(defaultValue = "DESC") String direction
    ){
        return ResponseEntity.status(HttpStatus.OK).body(commentService.getComments(tourId, page, size, sortBy, direction));
    }
}
