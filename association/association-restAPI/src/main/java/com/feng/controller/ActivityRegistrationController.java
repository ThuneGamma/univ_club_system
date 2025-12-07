package com.feng.controller;

import com.feng.entity.ActivityRegistration;
import com.feng.entity.ResponseResult;
import com.feng.service.ActivityRegistrationService;
import com.feng.util.ResponseResultUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@CrossOrigin
@RequestMapping("/activityRegistrations")
@Api(tags = "活动报名接口")
public class ActivityRegistrationController {

    @Autowired
    private ActivityRegistrationService registrationService;

    @PostMapping
    @ApiOperation("用户报名活动")
    public ResponseResult register(@RequestParam Integer activityId, @RequestParam Integer userId) {
        ActivityRegistration registration = registrationService.register(activityId, userId);
        return ResponseResultUtil.renderSuccess(registration);
    }

    @DeleteMapping("/{id}")
    @ApiOperation("取消报名")
    public ResponseResult cancel(@PathVariable Integer id) {
        registrationService.cancelRegistration(id);
        return ResponseResultUtil.renderSuccess("取消报名成功");
    }

    @GetMapping("/activity/{activityId}")
    @ApiOperation("查询活动的所有报名")
    public ResponseResult getByActivity(@PathVariable Integer activityId) {
        return ResponseResultUtil.renderSuccess(registrationService.getByActivityId(activityId));
    }

    @GetMapping("/user/{userId}")
    @ApiOperation("查询用户的所有报名")
    public ResponseResult getByUser(@PathVariable Integer userId) {
        return ResponseResultUtil.renderSuccess(registrationService.getByUserId(userId));
    }

    @GetMapping("/count/{activityId}")
    @ApiOperation("查询活动报名人数")
    public ResponseResult getCount(@PathVariable Integer activityId) {
        return ResponseResultUtil.renderSuccess(registrationService.getRegistrationCount(activityId));
    }

}