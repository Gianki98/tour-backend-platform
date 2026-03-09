package com.odissey.comment_service.report;

import com.odissey.comment_service.comment.CommentResponse;
import com.odissey.comment_service.commons.PaginatedResponse;
import com.odissey.comment_service.exception.ErrMsg;
import com.odissey.comment_service.exception.Exception400;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final ReportRepository reportRepository;

    public ReportResponse save(ReportRequest request, int reporter){
        return reportRepository.save(request, reporter);
    }

    public PaginatedResponse<ReportResponse> getReports(String status, int page, int size) {
        if(!"O".equals(status) && !"C".equals(status))
            throw new Exception400(ErrMsg.STATUS_NOT_ALLOWED);
        return getPaginatedReports(status, page, size);
    }

    public PaginatedResponse<ReportResponse> getPaginatedReports(String status, int page, int size) {
        // validazione della size
        if(size <= 0) size = 10;
        // validazione del numero di pagina
        if(page < 0) page = 0;
        // paginazione risultato
        List<ReportResponse> reports = reportRepository.getReports(status, page, size);
        int totalElements = reportRepository.getTotalElementsByStatus(status);
        int totalPages = (int) Math.ceil((double) totalElements / size);
        PaginatedResponse<ReportResponse> result = new PaginatedResponse<>(reports, totalPages, totalElements, page);
        return result;
    }

    public void changeReportStatus(ChangeStatusRequest request, int updatedBy) {
        String status = request.getStatus();
        if(status.equalsIgnoreCase("O"))
            throw new Exception400(ErrMsg.OPEN_NOT_ALLOWED);
        if(!status.equalsIgnoreCase("C"))
            throw new Exception400(ErrMsg.STATUS_NOT_ALLOWED);
        reportRepository.changeReportStatus(request.getCommentId(), request.getReasonId(), status, updatedBy);
    }
}
