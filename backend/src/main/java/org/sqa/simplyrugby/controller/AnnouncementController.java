package org.sqa.simplyrugby.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.sqa.simplyrugby.common.Result;
import org.sqa.simplyrugby.entity.Announcement;
import org.sqa.simplyrugby.service.AnnouncementService;
import org.sqa.simplyrugby.util.SnowflakeIdGenerator;

import java.time.LocalDateTime;

/**
 * Announcement Management Interface
 */
@RestController
@RequestMapping("/announcement")
@RequiredArgsConstructor
public class AnnouncementController {

    private final AnnouncementService announcementService;
    private final SnowflakeIdGenerator snowflakeIdGenerator;

    /**
     * Add announcement
     */
    @PostMapping
    public Result<Announcement> save(@RequestBody Announcement announcement) {
        // Validate required parameters
        if (announcement.getTitle() == null || announcement.getTitle().trim().isEmpty()) {
            return Result.failed("Title cannot be empty");
        }
        if (announcement.getContent() == null || announcement.getContent().trim().isEmpty()) {
            return Result.failed("Content cannot be empty");
        }
        
        // Set ID and publish time
        announcement.setId(String.valueOf(snowflakeIdGenerator.nextId()));
        announcement.setTime(LocalDateTime.now());
        
        announcementService.save(announcement);
        return Result.success(announcement);
    }

    /**
     * Update announcement
     */
    @PutMapping
    public Result<Announcement> update(@RequestBody Announcement announcement) {
        // Validate ID exists
        if (announcement.getId() == null || announcement.getId().trim().isEmpty()) {
            return Result.failed("Announcement ID cannot be empty");
        }
        
        // Validate required parameters
        if (announcement.getTitle() == null || announcement.getTitle().trim().isEmpty()) {
            return Result.failed("Title cannot be empty");
        }
        if (announcement.getContent() == null || announcement.getContent().trim().isEmpty()) {
            return Result.failed("Content cannot be empty");
        }
        
        // Check if announcement exists
        Announcement existingAnnouncement = announcementService.getById(announcement.getId());
        if (existingAnnouncement == null) {
            return Result.failed("Announcement does not exist");
        }
        
        // Update time
        announcement.setTime(LocalDateTime.now());
        
        announcementService.updateById(announcement);
        return Result.success(announcement);
    }

    /**
     * Delete announcement
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable String id) {
        // Check if announcement exists
        Announcement announcement = announcementService.getById(id);
        if (announcement == null) {
            return Result.failed("Announcement does not exist");
        }
        
        announcementService.removeById(id);
        return Result.success();
    }

    /**
     * Query announcement by ID
     */
    @GetMapping("/{id}")
    public Result<Announcement> getById(@PathVariable String id) {
        return Result.success(announcementService.getById(id));
    }

    /**
     * Get paginated announcement list
     * @param pageNum Page number (starts from 1)
     * @param pageSize Items per page
     * @return Paginated result
     */
    @GetMapping("/page")
    public Result<Page<Announcement>> page(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(announcementService.page(pageNum, pageSize));
    }

    @GetMapping("/latest")
    public Result<Announcement> getLatestAnnouncement() {
        return Result.success(announcementService.getLatestAnnouncement());
    }
} 