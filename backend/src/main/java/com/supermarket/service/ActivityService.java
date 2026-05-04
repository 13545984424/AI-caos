package com.supermarket.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.supermarket.entity.Activity;
import com.supermarket.util.PageResult;

import java.util.List;

public interface ActivityService extends IService<Activity> {
    PageResult getActivityList(Integer page, Integer pageSize, String keyword);
    List<Activity> getActiveActivities();
    boolean addActivity(Activity activity);
    boolean updateActivity(Activity activity);
    boolean deleteActivity(Integer activityId);
}