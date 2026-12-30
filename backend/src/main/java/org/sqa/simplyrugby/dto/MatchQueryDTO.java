package org.sqa.simplyrugby.dto;

import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/**
 * Match Query Parameters
 */
@Data
public class MatchQueryDTO {
    
    private String teamId;
    
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate startDate;
    
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate endDate;
    
    private String result;
    
    private String venue;    // Match venue
} 