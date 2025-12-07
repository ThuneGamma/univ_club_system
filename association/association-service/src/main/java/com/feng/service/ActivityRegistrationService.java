package com.feng.service;

import com.baomidou.mybatisplus.service.IService;
import com.feng.entity.ActivityRegistration;
import java.util.List;

public interface ActivityRegistrationService extends IService<ActivityRegistration> {
    ActivityRegistration register(Integer activityId, Integer userId);
    boolean cancelRegistration(Integer id);
    List<ActivityRegistration> getByActivityId(Integer activityId);
    List<ActivityRegistration> getByUserId(Integer userId);
    Integer getRegistrationCount(Integer activityId);
    void updateStatus(Integer id, Integer status);
}