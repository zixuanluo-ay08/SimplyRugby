package org.sqa.simplyrugby.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;

/**
 * Member Entity
 */
@Data
@TableName("member")
public class Member {
    
    @TableId
    private String id;
    
    private String userName;
    
    private String password;
    
    private String salt;
    
    private String name;
    
    private String address;
    
    private String postcode;
    
    private String sruNumber;
    
    private LocalDate dateOfBirth;
    
    private String telNumber;
    
    private String mobileNumber;
    
    private String email;
    
    private String avatar;
} 