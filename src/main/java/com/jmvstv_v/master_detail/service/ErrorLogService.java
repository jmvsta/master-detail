package com.jmvstv_v.master_detail.service;

import com.jmvstv_v.master_detail.entity.ErrorLog;
import com.jmvstv_v.master_detail.repository.ErrorLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ErrorLogService {

    @Autowired
    private ErrorLogRepository errorLogRepository;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void logError(String errorMessage, String details, String entityType, String operation) {
        try {
            ErrorLog errorLog = new ErrorLog(errorMessage, details, entityType, operation);
            errorLogRepository.save(errorLog);
        } catch (Exception e) {
            System.err.println("Failed to log error to database: " + e.getMessage());
            e.printStackTrace();
        }
    }
}

