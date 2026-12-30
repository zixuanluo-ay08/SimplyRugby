package org.sqa.simplyrugby.constant;

/**
 * Role Constants
 */
public class RoleConstant {
    
    /**
     * Membership Assistant
     */
    public static final String MEMBERSHIP_ASSISTANT = "Membership Assistant";
    
    /**
     * Non-player Member
     */
    public static final String NON_PLAYER_MEMBER = "Non-player Member";
    
    /**
     * Player Member
     */
    public static final String PLAYER_MEMBER = "Player Member";
    
    /**
     * Coach
     */
    public static final String COACH = "Coach";
    
    /**
     * Schedule Assistant
     */
    public static final String SCHEDULE_ASSISTANT = "Schedule Assistant";
    
    /**
     * Chairman
     */
    public static final String CHAIRMAN = "Chairman";
    
    /**
     * Get all role names
     */
    public static String[] getAllRoleNames() {
        return new String[]{
                MEMBERSHIP_ASSISTANT,
                NON_PLAYER_MEMBER,
                PLAYER_MEMBER,
                COACH,
                SCHEDULE_ASSISTANT,
                CHAIRMAN
        };
    }
    
    private RoleConstant() {
        // Private constructor to prevent instantiation
    }
} 