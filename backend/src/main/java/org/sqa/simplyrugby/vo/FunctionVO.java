package org.sqa.simplyrugby.vo;

import lombok.Data;

@Data
public class FunctionVO {
    private String functionId;
    private String functionName;
    private String url;
    private Boolean isMenu;
    private String parentId;
} 