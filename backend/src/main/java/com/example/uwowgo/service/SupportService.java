package com.example.uwowgo.service;

import com.example.uwowgo.common.PageResult;
import com.example.uwowgo.dto.SupportDto;
import java.util.List;
import java.util.Map;

public interface SupportService {
    Map<String, Object> createTicket(SupportDto.CreateTicketRequest request);

    List<Map<String, Object>> getUserTickets(Long userId);

    PageResult<Map<String, Object>> getAdminTickets(String status, int page, int size);

    Map<String, Object> getTicketDetail(Long id, Long requesterId, String requesterRole);

    Map<String, Object> sendMessage(Long id, SupportDto.SendMessageRequest request);

    Map<String, Object> updateStatus(Long id, String status);
}
