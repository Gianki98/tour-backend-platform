package com.odissey.comment_service.report;

import com.odissey.comment_service.exception.ErrMsg;
import com.odissey.comment_service.exception.Exception409;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReasonService {

    private final ReasonRepository reasonRepository;

    public String create(ReasonRequest request){
        int reason = reasonRepository.existsByReason(request.getReason().trim().toUpperCase());
        if(reason > 0)
            throw new Exception409(ErrMsg.REASON_ALREADY_EXISTS);
        reasonRepository.insert(request);
        return request.getReason().trim().toUpperCase()+" inserita con successo";
    }

    public String update(ReasonRequest request, int id){
        String newReason = request.getReason().trim().toUpperCase();
        int severity = request.getSeverity();
        int result = reasonRepository.existsReasonElsewhere(newReason, id);
        if(result > 0)
            throw new Exception409(ErrMsg.REASON_ALREADY_EXISTS);
        reasonRepository.update(newReason, severity, id);
        return "Motivazione "+id+" aggiornata con successo";
    }

    public List<ReasonResponse> finAll(){
        return reasonRepository.findAll();
    }
}
