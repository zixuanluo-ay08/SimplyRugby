package org.sqa.simplyrugby.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Announcement Entity
 */
@Data
@TableName("announcement")
public class Announcement {
    
    @TableId
    private String id;
    
    /**
     * Announcement title
     */
    private String title;
    
    /**
     * Announcement content
     */
    private String content;
    
    /**
     * Publication time
     */
    private LocalDateTime time;
} 