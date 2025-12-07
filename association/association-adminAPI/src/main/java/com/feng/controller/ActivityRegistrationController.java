package com.feng.controller;

import com.feng.entity.ActivityRegistration;
import com.feng.entity.ResponseResult;
import com.feng.enums.ErrorEnum;
import com.feng.exception.ParamInvalidException;
import com.feng.service.ActivityRegistrationService;
import com.feng.util.ResponseResultUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/activityRegistrations")
@Api(tags = "活动报名管理接口")
public class ActivityRegistrationController {
    @Autowired
    private ActivityRegistrationService registrationService;

    @GetMapping("/activity/{activityId}")
    @ApiOperation("查询活动的所有报名")
    public ResponseResult getByActivity(@PathVariable Integer activityId) {
        List<ActivityRegistration> registrations = registrationService.getByActivityId(activityId);
        return ResponseResultUtil.renderSuccess(registrations);
    }

    @GetMapping("/user/{userId}")
    @ApiOperation("查询用户的所有报名")
    public ResponseResult getByUser(@PathVariable Integer userId) {
        List<ActivityRegistration> registrations = registrationService.getByUserId(userId);
        return ResponseResultUtil.renderSuccess(registrations);
    }

    @GetMapping("/count/{activityId}")
    @ApiOperation("查询活动报名人数")
    public ResponseResult getCount(@PathVariable Integer activityId) {
        Integer count = registrationService.getRegistrationCount(activityId);
        return ResponseResultUtil.renderSuccess(count);
    }

    @PutMapping("/{id}")
    @ApiOperation("更新报名状态")
    public ResponseResult updateStatus(@PathVariable Integer id, @RequestBody Map<String, Integer> statusMap) {
        Integer status = statusMap.get("status");
        registrationService.updateStatus(id, status);
        return ResponseResultUtil.renderSuccess("状态更新成功");
    }

    @DeleteMapping("/{id}")
    @ApiOperation("删除报名记录")
    public ResponseResult delete(@PathVariable Integer id) {
        registrationService.cancelRegistration(id);
        return ResponseResultUtil.renderSuccess("删除成功");
    }
}