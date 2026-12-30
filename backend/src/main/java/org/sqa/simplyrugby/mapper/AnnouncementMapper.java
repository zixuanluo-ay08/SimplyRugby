package org.sqa.simplyrugby.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.sqa.simplyrugby.entity.Announcement;

@Mapper
public interface AnnouncementMapper extends BaseMapper<Announcement> {
} 