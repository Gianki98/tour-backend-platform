package com.odissey.comment_service.report;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/reasons")
@RequiredArgsConstructor
@Validated
public class ReasonController {

    private final ReasonService reasonService;

    @PostMapping
    public ResponseEntity<String> create(@RequestBody @Valid ReasonRequest request){
        return ResponseEntity.status(HttpStatus.CREATED).body(reasonService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<String> update(@RequestBody @Valid ReasonRequest request, @PathVariable @Positive int id){
        return ResponseEntity.status(HttpStatus.OK).body(reasonService.update(request, id));
    }

    @GetMapping
    public ResponseEntity<List<ReasonResponse>> findAll(){
        return ResponseEntity.status(HttpStatus.OK).body(reasonService.finAll());

    }
}
