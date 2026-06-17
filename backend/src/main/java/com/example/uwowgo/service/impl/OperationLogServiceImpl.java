package com.example.uwowgo.service.impl;

import com.example.uwowgo.entity.OperationLog;
import com.example.uwowgo.repository.OperationLogRepository;
import com.example.uwowgo.service.OperationLogService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Service
@RequiredArgsConstructor
public class OperationLogServiceImpl implements OperationLogService {
    private final OperationLogRepository operationLogRepository;

    @Override
    public void log(String moduleName, String operationType, String description) {
        ServletRequestAttributes attributes =
            (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();

        HttpServletRequest request = attributes == null ? null : attributes.getRequest();
        Long operatorId = null;
        String operatorRole = "SYSTEM";
        String requestIp = "127.0.0.1";

        if (request != null) {
            String operatorIdHeader = request.getHeader("X-User-Id");
            if (operatorIdHeader != null && !operatorIdHeader.isBlank()) {
                try {
                    operatorId = Long.parseLong(operatorIdHeader);
                } catch (NumberFormatException ignored) {
                    operatorId = null;
                }
            }
            String roleHeader = request.getHeader("X-User-Role");
            if (roleHeader != null && !roleHeader.isBlank()) {
                operatorRole = roleHeader;
            }
            requestIp = request.getHeader("X-Forwarded-For");
            if (requestIp == null || requestIp.isBlank()) {
                requestIp = request.getRemoteAddr();
            }
        }

        operationLogRepository.save(OperationLog.builder()
            .operatorId(operatorId)
            .operatorRole(operatorRole)
            .moduleName(moduleName)
            .operationType(operationType)
            .description(description)
            .requestIp(requestIp)
            .build());
    }
}
