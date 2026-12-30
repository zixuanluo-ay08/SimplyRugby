package org.sqa.simplyrugby.vo;

import lombok.Data;
import org.sqa.simplyrugby.entity.Team;

import java.time.LocalDate;

/**
 * Team Summary Information VO Class
 */
@Data
public class TeamSummaryVO {
    /**
     * Team ID
     */
    private String id;

    /**
     * Team Name
     */
    private String name;

    /**
     * Team Creation Date
     */
    private LocalDate createDate;

    /**
     * Team Logo
     */
    private String logo;

    /**
     * Team Member Count
     */
    private Integer memberCount;

    /**
     * Coach Information
     */
    private CoachInfo coach;

    @Data
    public static class CoachInfo {
        /**
         * Coach ID
         */
        private String id;

        /**
         * Coach Name
         */
        private String name;

        /**
         * Coach Telephone Number
         */
        private String telNumber;

        /**
         * Coach Mobile Number
         */
        private String mobileNumber;
    }
} 