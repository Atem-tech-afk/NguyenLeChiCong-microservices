package com.example.preparation_service.repository;

import com.example.preparation_service.entity.PreparationTicket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PreparationTicketRepository extends JpaRepository<PreparationTicket, Long> {
    List<PreparationTicket> findByStatusInOrderByReceivedTimeAsc(List<String> statuses);
    Optional<PreparationTicket> findByOrderId(Long orderId);
    List<PreparationTicket> findByBaristaId(Long baristaId);
}
