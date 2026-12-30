package org.sqa.simplyrugby.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.sqa.simplyrugby.common.Result;
import org.sqa.simplyrugby.entity.Ad;
import org.sqa.simplyrugby.service.AdService;
import org.springframework.util.StringUtils;
import org.sqa.simplyrugby.util.SnowflakeIdGenerator;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/**
 * Advertisement Management Interface
 */
@RestController
@RequestMapping("/ad")
@RequiredArgsConstructor
public class AdController {

    private final AdService adService;
    private final SnowflakeIdGenerator snowflakeIdGenerator;

    /**
     * Add advertisement
     * @param ad Advertisement information
     * @return Added advertisement information
     */
    @PostMapping
    public Result<Ad> save(@RequestBody Ad ad) {
        // Generate 20-digit ID using snowflake algorithm
        ad.setId(snowflakeIdGenerator.nextId());
        if (!adService.save(ad)) {
            return Result.failed("Failed to add advertisement");
        }
        return Result.success(ad);
    }

    /**
     * Get paginated advertisement list
     * @param page Page number
     * @param pageSize Items per page
     * @param title Title (optional, fuzzy search)
     * @return Paginated result
     */
    @GetMapping("/page")
    public Result<Page<Ad>> page(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String title) {
        
        Page<Ad> pageInfo = new Page<>(page, pageSize);
        LambdaQueryWrapper<Ad> queryWrapper = new LambdaQueryWrapper<>();
        
        // Add title fuzzy search condition
        if (StringUtils.hasText(title)) {
            queryWrapper.like(Ad::getTitle, title);
        }
        
        // Sort by sort field in ascending order
        queryWrapper.orderByAsc(Ad::getSort);
        
        adService.page(pageInfo, queryWrapper);
        return Result.success(pageInfo);
    }

    /**
     * Get advertisement details
     * @param id Advertisement ID
     * @return Advertisement details
     */
    @GetMapping("/{id}")
    public Result<Ad> getById(@PathVariable String id) {
        Ad ad = adService.getById(id);
        if (ad == null) {
            return Result.failed("Advertisement does not exist");
        }
        return Result.success(ad);
    }

    /**
     * Update advertisement
     * @param ad Advertisement information
     * @return Updated advertisement information
     */
    @PutMapping
    public Result<Ad> update(@RequestBody Ad ad) {
        if (ad.getId() == null) {
            return Result.failed("Advertisement ID cannot be empty");
        }
        
        if (!adService.updateById(ad)) {
            return Result.failed("Advertisement does not exist or update failed");
        }
        
        return Result.success(ad);
    }

    /**
     * Delete advertisement
     * @param id Advertisement ID
     * @return Operation result
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable String id) {
        if (!adService.removeById(id)) {
            return Result.failed("Advertisement does not exist or deletion failed");
        }
        return Result.success();
    }

    /**
     * Get all advertisements (sorted by sort field)
     */
    @GetMapping("/list")
    public Result<List<Ad>> list() {
        try {
            LambdaQueryWrapper<Ad> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.orderByAsc(Ad::getSort);
            List<Ad> list = adService.list(queryWrapper);
            return Result.success(list != null ? list : Collections.emptyList());
        } catch (Exception e) {
            return Result.failed("Failed to get advertisement list: " + e.getMessage());
        }
    }
} 