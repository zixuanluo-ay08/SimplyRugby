package org.sqa.simplyrugby.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * Advertisement Entity
 */
@Data
@TableName("ad")
public class Ad {
    
    @TableId
    private String id;
    
    private String title;
    
    private String img;
    
    private Integer sort;
} 