package com.example.preparation_service.service;

import com.example.preparation_service.entity.PreparationTicket;
import com.example.preparation_service.repository.PreparationTicketRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Service quản lý Phiếu pha chế & Hàng đợi Barista (preparation-service).
 */
@Service
public class PreparationService {

    private final PreparationTicketRepository ticketRepository;

    public PreparationService(PreparationTicketRepository ticketRepository) {
        this.ticketRepository = ticketRepository;
    }

    /** Lấy toàn bộ danh sách phiếu pha chế. */
    public List<PreparationTicket> getAllTickets() {
        return ticketRepository.findAll();
    }

    /** Tìm phiếu pha chế theo ID. */
    public Optional<PreparationTicket> getById(Long id) {
        return ticketRepository.findById(id);
    }

    /** Tìm phiếu pha chế theo Order ID. */
    public Optional<PreparationTicket> getByOrderId(Long orderId) {
        return ticketRepository.findByOrderId(orderId);
    }

    /** Lấy hàng đợi các phiếu đang chờ (WAITING) hoặc đang pha (BREWING), sắp xếp theo thời gian nhận. */
    public List<PreparationTicket> getActiveQueue() {
        return ticketRepository.findByStatusInOrderByReceivedTimeAsc(List.of("WAITING", "BREWING"));
    }

    /** Tạo phiếu pha chế mới (mặc định trạng thái WAITING nếu chưa có). */
    @Transactional
    public PreparationTicket create(PreparationTicket ticket) {
        ticket.setId(null);
        if (ticket.getStatus() == null || ticket.getStatus().isBlank()) {
            ticket.setStatus("WAITING");
        }
        return ticketRepository.save(ticket);
    }

    /** Phân công Barista xử lý phiếu, đồng thời chuyển trạng thái sang BREWING và ghi nhận startTime. */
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

    /** Cập nhật trạng thái phiếu và tự động ghi nhận mốc thời gian bắt đầu/hoàn thành. */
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

    /** Xóa phiếu pha chế theo ID. */
    @Transactional
    public boolean delete(Long id) {
        if (ticketRepository.existsById(id)) {
            ticketRepository.deleteById(id);
            return true;
        }
        return false;
    }
}
