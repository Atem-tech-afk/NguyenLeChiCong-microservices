package com.example.preparation_service.service;

import com.example.preparation_service.entity.PreparationTicket;
import com.example.preparation_service.repository.PreparationTicketRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class PreparationService {

    private final PreparationTicketRepository ticketRepository;

    public PreparationService(PreparationTicketRepository ticketRepository) {
        this.ticketRepository = ticketRepository;
    }

    public List<PreparationTicket> getAllTickets() {
        return ticketRepository.findAll();
    }

    public Optional<PreparationTicket> getById(Long id) {
        return ticketRepository.findById(id);
    }

    public Optional<PreparationTicket> getByOrderId(Long orderId) {
        return ticketRepository.findByOrderId(orderId);
    }

    public List<PreparationTicket> getActiveQueue() {
        return ticketRepository.findByStatusInOrderByReceivedTimeAsc(List.of("WAITING", "BREWING"));
    }

    @Transactional
    public PreparationTicket create(PreparationTicket ticket) {
        ticket.setId(null);
        if (ticket.getStatus() == null || ticket.getStatus().isBlank()) {
            ticket.setStatus("WAITING");
        }
        return ticketRepository.save(ticket);
    }

    @Transactional
    public Optional<PreparationTicket> assignBarista(Long id, Long baristaId, String baristaName) {
        return ticketRepository.findById(id).map(ticket -> {
            ticket.setBaristaId(baristaId);
            ticket.setBaristaName(baristaName);
            ticket.setStatus("BREWING");
            ticket.setStartTime(LocalDateTime.now());
            return ticketRepository.save(ticket);
        });
    }

    @Transactional
    public Optional<PreparationTicket> updateStatus(Long id, String status) {
        return ticketRepository.findById(id).map(ticket -> {
            ticket.setStatus(status);
            if ("BREWING".equalsIgnoreCase(status) && ticket.getStartTime() == null) {
                ticket.setStartTime(LocalDateTime.now());
            } else if ("COMPLETED".equalsIgnoreCase(status)) {
                ticket.setCompletedTime(LocalDateTime.now());
            }
            return ticketRepository.save(ticket);
        });
    }

    @Transactional
    public boolean delete(Long id) {
        if (ticketRepository.existsById(id)) {
            ticketRepository.deleteById(id);
            return true;
        }
        return false;
    }
}
