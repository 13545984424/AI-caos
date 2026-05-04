package com.supermarket.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.supermarket.entity.Activity;
import com.supermarket.mapper.ActivityMapper;
import com.supermarket.service.ActivityService;
import com.supermarket.util.PageResult;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ActivityServiceImpl extends ServiceImpl<ActivityMapper, Activity> implements ActivityService {

    @Override
    public PageResult getActivityList(Integer page, Integer pageSize, String keyword) {
        LambdaQueryWrapper<Activity> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(Activity::getActivityName, keyword)
                   .or()
                   .like(Activity::getDescription, keyword);
        }
        Long total = baseMapper.selectCount(wrapper);

        wrapper.orderByDesc(Activity::getCreateTime);
        wrapper.last("LIMIT " + (page - 1) * pageSize + ", " + pageSize);
        List<Activity> list = baseMapper.selectList(wrapper);

        List<Map<String, Object>> result = new ArrayList<>();
        for (Activity activity : list) {
            Map<String, Object> map = new HashMap<>();
            map.put("activityId", activity.getActivityId());
            map.put("activityName", activity.getActivityName());
            map.put("activityType", activity.getActivityType());
            map.put("discountValue", activity.getDiscountValue());
            map.put("threshold", activity.getThreshold());
            map.put("startTime", activity.getStartTime());
            map.put("endTime", activity.getEndTime());
            map.put("description", activity.getDescription());
            map.put("status", activity.getStatus());
            map.put("createTime", activity.getCreateTime());
            result.add(map);
        }

        PageResult pageResult = new PageResult();
        pageResult.setTotal(total);
        pageResult.setRecords(result);
        return pageResult;
    }

    @Override
    public List<Activity> getActiveActivities() {
        LambdaQueryWrapper<Activity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Activity::getStatus, 1);
        wrapper.le(Activity::getStartTime, LocalDateTime.now());
        wrapper.ge(Activity::getEndTime, LocalDateTime.now());
        wrapper.orderByDesc(Activity::getCreateTime);
        return baseMapper.selectList(wrapper);
    }

    @Override
    public boolean addActivity(Activity activity) {
        if (activity.getStatus() == null) {
            activity.setStatus(1);
        }
        return baseMapper.insert(activity) > 0;
    }

    @Override
    public boolean updateActivity(Activity activity) {
        return baseMapper.updateById(activity) > 0;
    }

    @Override
    public boolean deleteActivity(Integer activityId) {
        return baseMapper.deleteById(activityId) > 0;
    }
}