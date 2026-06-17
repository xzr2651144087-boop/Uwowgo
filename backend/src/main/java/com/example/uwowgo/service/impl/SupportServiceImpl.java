package com.example.uwowgo.service.impl;

import com.example.uwowgo.common.BusinessException;
import com.example.uwowgo.common.NoGenerator;
import com.example.uwowgo.common.PageResult;
import com.example.uwowgo.dto.SupportDto;
import com.example.uwowgo.entity.OrderEntity;
import com.example.uwowgo.entity.SupportMessage;
import com.example.uwowgo.entity.SupportTicket;
import com.example.uwowgo.entity.User;
import com.example.uwowgo.repository.OrderRepository;
import com.example.uwowgo.repository.SupportMessageRepository;
import com.example.uwowgo.repository.SupportTicketRepository;
import com.example.uwowgo.repository.UserRepository;
import com.example.uwowgo.service.NotificationService;
import com.example.uwowgo.service.SupportService;
import jakarta.persistence.criteria.Predicate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class SupportServiceImpl implements SupportService {
    private final SupportTicketRepository supportTicketRepository;
    private final SupportMessageRepository supportMessageRepository;
    private final UserRepository userRepository;
    private final OrderRepository orderRepository;
    private final NotificationService notificationService;

    @Override
    @Transactional
    public Map<String, Object> createTicket(SupportDto.CreateTicketRequest request) {
        userRepository.findById(request.userId()).orElseThrow(() -> new BusinessException("用户不存在"));
        if (request.orderId() != null) {
            OrderEntity order = orderRepository.findByIdAndUserId(request.orderId(), request.userId())
                .orElseThrow(() -> new BusinessException("订单不存在"));
            if (!request.userId().equals(order.getUserId())) {
                throw new BusinessException("无权关联该订单");
            }
        }

        LocalDateTime now = LocalDateTime.now();
        SupportTicket ticket = supportTicketRepository.save(SupportTicket.builder()
            .ticketNo(NoGenerator.generate("CS"))
            .userId(request.userId())
            .orderId(request.orderId())
            .subject(request.subject().trim())
            .status("OPEN")
            .lastMessageAt(now)
            .build());

        supportMessageRepository.save(SupportMessage.builder()
            .ticketId(ticket.getId())
            .senderId(request.userId())
            .senderRole("CUSTOMER")
            .content(request.content().trim())
            .build());

        notificationService.create(request.userId(), "客服工单已创建", "工单 " + ticket.getTicketNo() + " 已创建，我们会尽快处理。", "SUPPORT", ticket.getId());
        return buildTicketDetail(ticket);
    }

    @Override
    public List<Map<String, Object>> getUserTickets(Long userId) {
        return supportTicketRepository.findByUserIdOrderByUpdatedAtDesc(userId).stream()
            .map(this::buildTicketSummary)
            .toList();
    }

    @Override
    public PageResult<Map<String, Object>> getAdminTickets(String status, int page, int size) {
        Specification<SupportTicket> specification = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (StringUtils.hasText(status)) {
                predicates.add(cb.equal(root.get("status"), status.trim().toUpperCase()));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };

        Page<SupportTicket> result = supportTicketRepository.findAll(
            specification,
            PageRequest.of(Math.max(page, 1) - 1, size, Sort.by(Sort.Direction.DESC, "updatedAt"))
        );
        List<Map<String, Object>> records = result.getContent().stream()
            .map(this::buildTicketSummary)
            .toList();
        return new PageResult<>(records, result.getTotalElements(), Math.max(page, 1), size);
    }

    @Override
    public Map<String, Object> getTicketDetail(Long id, Long requesterId, String requesterRole) {
        SupportTicket ticket = getTicket(id, requesterId, requesterRole);
        return buildTicketDetail(ticket);
    }

    @Override
    @Transactional
    public Map<String, Object> sendMessage(Long id, SupportDto.SendMessageRequest request) {
        SupportTicket ticket = getTicket(id, request.senderId(), request.senderRole());
        String senderRole = request.senderRole().trim().toUpperCase();

        if ("CUSTOMER".equals(senderRole) && !ticket.getUserId().equals(request.senderId())) {
            throw new BusinessException("无权向该工单发送消息");
        }

        supportMessageRepository.save(SupportMessage.builder()
            .ticketId(ticket.getId())
            .senderId(request.senderId())
            .senderRole(senderRole)
            .content(request.content().trim())
            .build());

        ticket.setLastMessageAt(LocalDateTime.now());
        if ("ADMIN".equals(senderRole) && "OPEN".equals(ticket.getStatus())) {
            ticket.setStatus("PROCESSING");
        }
        if ("CUSTOMER".equals(senderRole) && "CLOSED".equals(ticket.getStatus())) {
            ticket.setStatus("PROCESSING");
        }
        supportTicketRepository.save(ticket);

        if ("ADMIN".equals(senderRole)) {
            notificationService.create(ticket.getUserId(), "客服已回复", "工单 " + ticket.getTicketNo() + " 收到新的客服回复。", "SUPPORT", ticket.getId());
        }
        return buildTicketDetail(ticket);
    }

    @Override
    @Transactional
    public Map<String, Object> updateStatus(Long id, String status) {
        SupportTicket ticket = supportTicketRepository.findById(id).orElseThrow(() -> new BusinessException("客服工单不存在"));
        String targetStatus = status == null ? "" : status.trim().toUpperCase();
        if (!List.of("OPEN", "PROCESSING", "CLOSED").contains(targetStatus)) {
            throw new BusinessException("不支持的工单状态");
        }
        ticket.setStatus(targetStatus);
        supportTicketRepository.save(ticket);
        notificationService.create(ticket.getUserId(), "工单状态已更新", "工单 " + ticket.getTicketNo() + " 当前状态：" + targetStatus, "SUPPORT", ticket.getId());
        return buildTicketDetail(ticket);
    }

    private SupportTicket getTicket(Long id, Long requesterId, String requesterRole) {
        String role = requesterRole == null ? "" : requesterRole.trim().toUpperCase();
        if ("ADMIN".equals(role)) {
            return supportTicketRepository.findById(id).orElseThrow(() -> new BusinessException("客服工单不存在"));
        }
        return supportTicketRepository.findByIdAndUserId(id, requesterId)
            .orElseThrow(() -> new BusinessException("客服工单不存在"));
    }

    private Map<String, Object> buildTicketSummary(SupportTicket ticket) {
        Map<Long, User> userMap = userRepository.findAllById(List.of(ticket.getUserId())).stream()
            .collect(Collectors.toMap(User::getId, Function.identity()));
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("id", ticket.getId());
        row.put("ticketNo", ticket.getTicketNo());
        row.put("userId", ticket.getUserId());
        row.put("username", userMap.containsKey(ticket.getUserId()) ? userMap.get(ticket.getUserId()).getUsername() : "");
        row.put("orderId", ticket.getOrderId());
        row.put("subject", ticket.getSubject());
        row.put("status", ticket.getStatus());
        row.put("lastMessageAt", ticket.getLastMessageAt());
        row.put("createdAt", ticket.getCreatedAt());
        return row;
    }

    private Map<String, Object> buildTicketDetail(SupportTicket ticket) {
        Map<String, Object> detail = buildTicketSummary(ticket);
        List<SupportMessage> messages = supportMessageRepository.findByTicketIdOrderByCreatedAtAsc(ticket.getId());
        detail.put("messages", messages.stream().map(message -> {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", message.getId());
            row.put("ticketId", message.getTicketId());
            row.put("senderId", message.getSenderId());
            row.put("senderRole", message.getSenderRole());
            row.put("content", message.getContent());
            row.put("createdAt", message.getCreatedAt());
            return row;
        }).toList());
        return detail;
    }
}
