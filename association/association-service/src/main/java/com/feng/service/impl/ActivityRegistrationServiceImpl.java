package com.feng.service.impl;

import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.feng.dao.ActivityRegistrationMapper;
import com.feng.entity.ActivityRegistration;
import com.feng.enums.ErrorEnum;
import com.feng.service.ActivityRegistrationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

import com.feng.entity.User;
import com.feng.service.UserService;
import com.feng.exception.BusinessException;

@Service
public class ActivityRegistrationServiceImpl extends ServiceImpl<ActivityRegistrationMapper, ActivityRegistration>
        implements ActivityRegistrationService {

    @Autowired
    private ActivityRegistrationMapper registrationMapper;

    @Autowired
    private UserService userService;

    @Override
    public ActivityRegistration register(Integer activityId, Integer userId) {

        // 获取用户信息
        User user = userService.getById(userId);
        if (user == null) {
            throw new BusinessException(ErrorEnum.BUSINESS_EXCEPTION.setMsg("用户不存在"));
        }

        ActivityRegistration registration = new ActivityRegistration();
        registration.setActivityId(activityId);
        registration.setUserId(userId);
        registration.setStatus(0);

        // 同步用户信息
        registration.setUserName(user.getName());
        registration.setUserGender(user.getSex());
        registration.setUserInstitute(user.getInstitute());

        registrationMapper.insert(registration);
        return registration;
    }

    @Override
    public boolean cancelRegistration(Integer id) {
        return registrationMapper.deleteById(id) > 0;
    }

    @Override
    public List<ActivityRegistration> getByActivityId(Integer activityId) {
        return registrationMapper.findByActivityId(activityId);
    }

    @Override
    public List<ActivityRegistration> getByUserId(Integer userId) {
        return registrationMapper.findByUserId(userId);
    }

    @Override
    public Integer getRegistrationCount(Integer activityId) {
        return registrationMapper.countByActivityId(activityId);
    }
    @Override
    public void updateStatus(Integer id, Integer status) {
        ActivityRegistration registration = selectById(id);
        if (registration != null) {
            registration.setStatus(status);
            updateById(registration);
        }
    }
}