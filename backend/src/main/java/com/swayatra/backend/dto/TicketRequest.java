package com.swayatra.backend.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TicketRequest {
    private Long userId;
    private String source;
    private String destination;
    
    // We use capital 'D' Double so we can check if it is null 
    // without getting the "bad operand types" error.
    private Double baseFare; 
}