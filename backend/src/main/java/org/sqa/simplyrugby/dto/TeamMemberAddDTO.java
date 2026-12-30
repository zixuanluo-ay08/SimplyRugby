package org.sqa.simplyrugby.dto;

import lombok.Data;

import java.util.List;

/**
 * Request parameters for batch adding players to team
 */
@Data
public class TeamMemberAddDTO {
    /**
     * Team ID
     */
    private String teamId;

    /**
     * List of player IDs to add
     */
    private List<String> memberIds;
} 