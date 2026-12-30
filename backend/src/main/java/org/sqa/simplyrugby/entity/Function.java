package org.sqa.simplyrugby.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("function")
public class Function {
    private String id;
    private String name;
    private String url;
    private Boolean isMenu;
    private String parentId;
} 