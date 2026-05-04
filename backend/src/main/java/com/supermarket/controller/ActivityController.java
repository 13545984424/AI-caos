package com.supermarket.controller;

import com.supermarket.entity.Activity;
import com.supermarket.service.ActivityService;
import com.supermarket.util.PageResult;
import com.supermarket.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/activity")
public class ActivityController {

    @Autowired
    private ActivityService activityService;

    @GetMapping("/list")
    public Result<?> getActivityList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword) {
        PageResult result = activityService.getActivityList(page, pageSize, keyword);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result<?> getActivityById(@PathVariable Integer id) {
        Activity activity = activityService.getById(id);
        return Result.success(activity);
    }

    @GetMapping("/active")
    public Result<?> getActiveActivities() {
        List<Activity> list = activityService.getActiveActivities();
        return Result.success(list);
    }

    @PostMapping
    public Result<?> addActivity(@RequestBody Activity activity) {
        boolean result = activityService.addActivity(activity);
        return Result.success(result);
    }

    @PutMapping
    public Result<?> updateActivity(@RequestBody Activity activity) {
        boolean result = activityService.updateActivity(activity);
        return Result.success(result);
    }

    @DeleteMapping("/{id}")
    public Result<?> deleteActivity(@PathVariable Integer id) {
        boolean result = activityService.deleteActivity(id);
        return Result.success(result);
    }

    @PutMapping("/{id}/status")
    public Result<?> updateStatus(@PathVariable Integer id, @RequestParam Integer status) {
        Activity activity = activityService.getById(id);
        if (activity == null) {
            return Result.error("活动不存在");
        }
        activity.setStatus(status);
        boolean result = activityService.updateActivity(activity);
        return Result.success(result);
    }
}