package org.sqa.simplyrugby.dto;

import lombok.Data;
import java.time.LocalDate;

/**
 * Member Update DTO
 */
@Data
public class MemberUpdateDTO {
    // Basic Member information
    private String id;  // Member ID
    private String name;
    private String address;
    private String postcode;
    private String sruNumber;
    private LocalDate dateOfBirth;
    private String telNumber;
    private String mobileNumber;
    private String email;
    private String avatar;
    
    // Password information (optional)
    private String password;
    
    // Player-specific information (if Player Member)
    private String position;
    private String teamId;
    private String guardian1Name;
    private String guardian1Relationship;
    private String guardian1Address;
    private String guardian1Tel;
    private String guardian2Name;
    private String guardian2Relationship;
    private String guardian2Address;
    private String guardian2Tel;
    private String doctorName;
    private String doctorTel;
    private String doctorAddress;
    private String knownHealthIssues;
} 