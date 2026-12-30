package org.sqa.simplyrugby.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import org.sqa.simplyrugby.entity.Announcement;

/**
 * Announcement Service Interface
 */
public interface AnnouncementService extends IService<Announcement> {
    
    /**
     * Get paginated announcement list
     * @param pageNum Page number
     * @param pageSize Page size
     * @return Paginated results
     */
    Page<Announcement> page(Integer pageNum, Integer pageSize);

    /**
     * Get the latest announcement
     */
    Announcement getLatestAnnouncement();
} 