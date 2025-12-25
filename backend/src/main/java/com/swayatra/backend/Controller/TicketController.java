package com.swayatra.backend.Controller;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping; // FIX: Added missing import
import org.springframework.web.bind.annotation.RestController;

import com.swayatra.backend.Model.Ticket;
import com.swayatra.backend.Model.User;
import com.swayatra.backend.Repository.UserRepository;
import com.swayatra.backend.Service.TicketService;
import com.swayatra.backend.Service.UserService;

@RestController
@RequestMapping("/api/tickets")
@CrossOrigin(origins = "*", allowedHeaders = "*")
public class TicketController {

    @Autowired
    private TicketService ticketService;

    @Autowired
    private UserService userService; // FIX: Added the missing userService injection

    @Autowired
    private UserRepository userRepository; // Now used for validation

    @PostMapping("/book")
    public ResponseEntity<?> bookTicket(@RequestBody Map<String, Object> ticketRequest) {
        try {
            // Extract fields
            String source = (String) ticketRequest.get("source");
            String destination = (String) ticketRequest.get("destination");
            String busType = (String) ticketRequest.get("busType");
            
            Double fare = 0.0;
            if (ticketRequest.get("fare") != null) {
                fare = ((Number) ticketRequest.get("fare")).doubleValue();
            } else if (ticketRequest.get("amount") != null) {
                fare = ((Number) ticketRequest.get("amount")).doubleValue();
            }
            
            Object userIdObj = ticketRequest.get("userId");
            if (userIdObj == null) return ResponseEntity.badRequest().body(Map.of("error", "User ID missing"));
            Long userId = Long.valueOf(userIdObj.toString());

            // FIX: Use userRepository to check if user exists
            Optional<User> userOpt = userRepository.findById(userId);
            if (userOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "User not found"));
            }

            Ticket ticket = new Ticket();
            ticket.setSource(source);
            ticket.setDestination(destination);
            ticket.setBusType(busType);
            ticket.setFare(fare);
            ticket.setAmount(fare);
            ticket.setUser(userOpt.get());
            ticket.setStatus(ticketRequest.getOrDefault("status", "ACTIVE").toString());

            // Date parsing
            if (ticketRequest.containsKey("travelDate") && ticketRequest.get("travelDate") != null) {
                String travelDateStr = ticketRequest.get("travelDate").toString();
                ticket.setTravelDate(LocalDate.parse(travelDateStr.split("T")[0]));
            } else {
                ticket.setTravelDate(LocalDate.now());
            }

            // FIX: Changed 'createTicket' to 'bookTicket' to match your Service
            Ticket savedTicket = ticketService.bookTicket(ticket);
            return ResponseEntity.ok(savedTicket);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "Booking failed: " + e.getMessage()));
        }
    }

    @GetMapping("/active/{userId}")
    public ResponseEntity<?> getActiveTicket(@PathVariable Long userId) {
        try {
            List<Ticket> activeTickets = ticketService.getActiveTicketsByUserId(userId);
            if (activeTickets.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "No active tickets"));
            }
            return ResponseEntity.ok(activeTickets.get(0));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/verify/{ticketId}")
    public ResponseEntity<?> verifyTicket(@PathVariable String ticketId) {
        try {
            Optional<Ticket> ticketOpt;
            try {
                Long numericId = Long.parseLong(ticketId);
                ticketOpt = ticketService.getTicketById(numericId);
            } catch (NumberFormatException e) {
                ticketOpt = ticketService.getTicketByTicketId(ticketId);
            }

            if (ticketOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Ticket not found"));
            }
            return ResponseEntity.ok(ticketOpt.get());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", e.getMessage()));
        }
    }
}