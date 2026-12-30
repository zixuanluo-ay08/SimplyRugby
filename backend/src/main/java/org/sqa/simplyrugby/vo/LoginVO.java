package org.sqa.simplyrugby.vo;

import lombok.Data;

@Data
public class LoginVO {
    private String token;

    public static LoginVO of(String token) {
        LoginVO loginVO = new LoginVO();
        loginVO.setToken(token);
        return loginVO;
    }
} 