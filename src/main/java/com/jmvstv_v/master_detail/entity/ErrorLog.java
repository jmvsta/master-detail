package com.jmvstv_v.master_detail.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "error_logs")
public class ErrorLog {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "error_log_seq")
    @SequenceGenerator(name = "error_log_seq", sequenceName = "error_log_seq", allocationSize = 1)
    private Long id;

    @Column(nullable = false)
    private LocalDateTime timestamp;

    @Column(nullable = false, length = 500)
    private String errorMessage;

    @Column(length = 1000)
    private String details;

    @Column(length = 100)
    private String entityType;

    @Column(length = 100)
    private String operation;

    public ErrorLog() {
        this.timestamp = LocalDateTime.now();
    }

    public ErrorLog(String errorMessage, String details, String entityType, String operation) {
        this();
        this.errorMessage = errorMessage;
        this.details = details;
        this.entityType = entityType;
        this.operation = operation;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public String getDetails() {
        return details;
    }

    public void setDetails(String details) {
        this.details = details;
    }

    public String getEntityType() {
        return entityType;
    }

    public void setEntityType(String entityType) {
        this.entityType = entityType;
    }

    public String getOperation() {
        return operation;
    }

    public void setOperation(String operation) {
        this.operation = operation;
    }
}

