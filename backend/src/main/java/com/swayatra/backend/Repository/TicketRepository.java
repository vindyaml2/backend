package com.swayatra.backend.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.swayatra.backend.Model.Ticket;

@Repository
public interface TicketRepository extends JpaRepository<Ticket, Long> {
    
    // 1. Find ticket by numeric database ID (Long)
    // Optional<Ticket> findById(Long id); // Inherited from JpaRepository, no need to redefine
    
    // 2. Find ticket by String ticket ID (e.g., "TKT-ABC12345")
    Optional<Ticket> findByTicketId(String ticketId);
    
    // 3. Find all active tickets for a user (Used for current journey display)
    @Query("SELECT t FROM Ticket t WHERE t.user.id = :userId AND t.status = 'ACTIVE' ORDER BY t.id DESC")
    List<Ticket> findActiveTicketsByUserId(@Param("userId") Long userId);
    
    // 4. Find all tickets for a user (Used for Booking History)
    @Query("SELECT t FROM Ticket t WHERE t.user.id = :userId ORDER BY t.id DESC")
    List<Ticket> findAllByUserId(@Param("userId") Long userId);
    
    // 5. Find by ticket status (e.g., BOOKED, EXPIRED, CANCELLED)
    List<Ticket> findByStatus(String status);
    
    // 6. Check if ticket exists by ticketId (Prevents duplicate ticket generation)
    boolean existsByTicketId(String ticketId);

    // 7. Find tickets by travel date (Useful for admin reports)
    List<Ticket> findByTravelDate(LocalDate travelDate);

    // 8. Find tickets by bus type (BMTC or KSRTC)
    List<Ticket> findByBusType(String busType);
}