package com.example.uwowgo.service;

public interface OperationLogService {
    void log(String moduleName, String operationType, String description);
}
