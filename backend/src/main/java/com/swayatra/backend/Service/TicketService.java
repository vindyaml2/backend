package com.swayatra.backend.Service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.swayatra.backend.Model.Ticket;
import com.swayatra.backend.Repository.TicketRepository;

@Service
public class TicketService {

    @Autowired
    private TicketRepository ticketRepository;

    /**
     * Book/Save a ticket
     */
    public Ticket bookTicket(Ticket ticket) {
        return ticketRepository.save(ticket);
    }

    /**
     * Get ticket by numeric ID (Long)
     */
    public Optional<Ticket> getTicketById(Long id) {
        return ticketRepository.findById(id);
    }

    /**
     * Get ticket by string ticketId (e.g., "TKT-ABC123")
     */
    public Optional<Ticket> getTicketByTicketId(String ticketId) {
        return ticketRepository.findByTicketId(ticketId);
    }

    /**
     * Get all active tickets for a user
     */
    public List<Ticket> getActiveTicketsByUserId(Long userId) {
        return ticketRepository.findActiveTicketsByUserId(userId);
    }

    /**
     * Get all tickets for a user
     */
    public List<Ticket> getAllTicketsByUserId(Long userId) {
        return ticketRepository.findAllByUserId(userId);
    }

    /**
     * Get all tickets by status
     */
    public List<Ticket> getTicketsByStatus(String status) {
        return ticketRepository.findByStatus(status);
    }

    /**
     * Check if ticket exists by ticketId
     */
    public boolean ticketExists(String ticketId) {
        return ticketRepository.existsByTicketId(ticketId);
    }

    /**
     * Delete a ticket
     */
    public void deleteTicket(Long id) {
        ticketRepository.deleteById(id);
    }
}