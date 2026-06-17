package com.example.uwowgo.repository;

import com.example.uwowgo.entity.SupportTicket;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface SupportTicketRepository extends JpaRepository<SupportTicket, Long>, JpaSpecificationExecutor<SupportTicket> {
    List<SupportTicket> findByUserIdOrderByUpdatedAtDesc(Long userId);

    Optional<SupportTicket> findByIdAndUserId(Long id, Long userId);
}
