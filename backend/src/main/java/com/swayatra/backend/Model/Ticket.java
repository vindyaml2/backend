package com.swayatra.backend.Model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "tickets")
public class Ticket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String ticketId;

    @Column(nullable = false)
    private String source;

    @Column(nullable = false)
    private String destination;

    /**
     * FIX: Your logs show the DB column is 'busType'. 
     * Mapping it here ensures Hibernate uses the correct name.
     */
    @Column(name = "busType", nullable = false)
    private String busType;

    @Column(nullable = false)
    private Double fare = 0.0;

    @Column(nullable = false)
    private Double amount = 0.0;

    private LocalDate travelDate;
    private String bookingDate;

    @Column(nullable = false)
    private String status = "BOOKED"; 

    @Column(name = "issue_time")
    private LocalDateTime issueTime;

    @Column(name = "expiry_time")
    private LocalDateTime expiryTime;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id", nullable = false)
    @JsonIgnoreProperties({"password", "tickets"}) 
    private User user;

    public Ticket() {}

    @PrePersist
    protected void onCreate() {
        if (this.ticketId == null) {
            this.ticketId = "TKT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        }
        LocalDateTime now = LocalDateTime.now();
        if (this.bookingDate == null) this.bookingDate = now.toString();
        if (this.issueTime == null) this.issueTime = now;
        if (this.expiryTime == null) this.expiryTime = now.plusHours(24);

        // Sync price fields
        if (this.amount != null && (this.fare == null || this.fare == 0.0)) this.fare = this.amount;
        else if (this.fare != null && (this.amount == null || this.amount == 0.0)) this.amount = this.fare;
    }

    // --- Getters and Setters ---
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTicketId() { return ticketId; }
    public void setTicketId(String ticketId) { this.ticketId = ticketId; }
    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }
    public String getDestination() { return destination; }
    public void setDestination(String destination) { this.destination = destination; }
    public String getBusType() { return busType; }
    public void setBusType(String busType) { this.busType = busType; }
    public Double getFare() { return fare; }
    public void setFare(Double fare) { this.fare = fare; }
    public Double getAmount() { return amount; }
    public void setAmount(Double amount) { this.amount = amount; }
    public LocalDate getTravelDate() { return travelDate; }
    public void setTravelDate(LocalDate travelDate) { this.tr0avelDate = travelDate; }
    public String getBookingDate() { return bookingDate; }
    public void setBookingDate(String bookingDate) { this.bookingDate = bookingDate; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getIssueTime() { return issueTime; }
    public void setIssueTime(LocalDateTime issueTime) { this.issueTime = issueTime; }
    public LocalDateTime getExpiryTime() { return expiryTime; }
    public void setExpiryTime(LocalDateTime expiryTime) { this.expiryTime = expiryTime; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
}