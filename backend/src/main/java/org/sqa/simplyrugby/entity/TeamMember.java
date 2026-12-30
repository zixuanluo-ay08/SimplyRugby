package org.sqa.simplyrugby.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("team_member")
public class TeamMember {
    private String id;
    private String teamId;
    private String memberId;
} 