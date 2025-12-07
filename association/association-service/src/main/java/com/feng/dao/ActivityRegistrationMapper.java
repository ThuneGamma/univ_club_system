package com.feng.dao;

import com.baomidou.mybatisplus.mapper.BaseMapper;
import com.feng.entity.ActivityRegistration;
import java.util.List;

public interface ActivityRegistrationMapper extends BaseMapper<ActivityRegistration> {
    List<ActivityRegistration> findByActivityId(Integer activityId);
    List<ActivityRegistration> findByUserId(Integer userId);
    Integer countByActivityId(Integer activityId);
}