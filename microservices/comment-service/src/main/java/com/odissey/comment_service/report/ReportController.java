package com.odissey.comment_service.report;

import com.odissey.comment_service.commons.PaginatedResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/reports")
public class ReportController {

    private final ReportService reportService;

    @PostMapping
    public ResponseEntity<ReportResponse> save(
            @RequestBody @Valid ReportRequest request,
            @RequestHeader("X-User-Id") int reporter){
        return ResponseEntity.status(HttpStatus.CREATED).body(reportService.save(request, reporter));
    }

    @GetMapping("/{status}")
    public ResponseEntity<PaginatedResponse<ReportResponse>> getReports(
            @PathVariable @NotBlank @Size(min = 1, max = 1) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "3") int size
    ){
        // risultati paginati e ordinati per severity DESC, created_at ASC
        return ResponseEntity.status(HttpStatus.OK).body(reportService.getReports(status, page, size));
    }

    @PatchMapping
    public ResponseEntity<Void> changeReportStatus(
            @RequestBody @Valid ChangeStatusRequest request,
            @RequestHeader("X-User-Id") int updatedBy
    ){
        reportService.changeReportStatus(request, updatedBy);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}
