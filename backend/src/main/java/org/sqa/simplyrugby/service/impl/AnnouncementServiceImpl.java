package org.sqa.simplyrugby.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import org.sqa.simplyrugby.entity.Announcement;
import org.sqa.simplyrugby.mapper.AnnouncementMapper;
import org.sqa.simplyrugby.service.AnnouncementService;

/**
 * Announcement Service Implementation
 */
@Service
public class AnnouncementServiceImpl extends ServiceImpl<AnnouncementMapper, Announcement> implements AnnouncementService {

    @Override
    public Page<Announcement> page(Integer pageNum, Integer pageSize) {
        // Create pagination object
        Page<Announcement> page = new Page<>(pageNum, pageSize);
        
        // Build query conditions, sort by time in descending order
        LambdaQueryWrapper<Announcement> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.orderByDesc(Announcement::getTime);
        
        // Execute paginated query
        return page(page, queryWrapper);
    }

    @Override
    public Announcement getLatestAnnouncement() {
        // Build query conditions
        LambdaQueryWrapper<Announcement> queryWrapper = new LambdaQueryWrapper<>();
        // Sort by time in descending order
        queryWrapper.orderByDesc(Announcement::getTime);
        // Query only one record
        queryWrapper.last("LIMIT 1");
        // Execute query
        return this.getOne(queryWrapper);
    }
} 