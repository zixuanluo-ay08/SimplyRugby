package org.sqa.simplyrugby.dto;

import lombok.Data;
import java.time.LocalDate;

/**
 * Member Registration DTO
 */
@Data
public class MemberRegisterDTO {
    // Basic Member information
    private String userName;
    private String password;
    private String name;
    private String address;
    private String postcode;
    private String sruNumber;
    private LocalDate dateOfBirth;
    private String telNumber;
    private String mobileNumber;
    private String email;
    private String avatar;
    private String memberType;  // Corresponds to roleName in role table
    
    // Player-specific information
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