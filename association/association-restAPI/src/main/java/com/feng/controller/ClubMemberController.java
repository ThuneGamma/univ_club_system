package com.feng.controller;

import com.feng.entity.ClubMember;
import com.feng.entity.ResponseResult;
import com.feng.enums.ErrorEnum;
import com.feng.service.ClubMemberService;
import com.feng.util.ResponseResultUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@CrossOrigin
@RequestMapping("/clubMembers")
@Api(tags = "社团成员接口")
public class ClubMemberController {

    @Autowired
    private ClubMemberService clubMemberService;

    @PostMapping
    @ApiOperation("申请加入社团")
    public ResponseResult apply(@RequestParam(required = false) Integer clubId,
                                @RequestParam(required = false) Integer userId) {
        if (clubId == null) {
            return ResponseResultUtil.renderError(ErrorEnum.INVALIDATE_PARAM_EXCEPTION.setMsg("社团ID不能为空"));
        }
        if (userId == null) {
            return ResponseResultUtil.renderError(ErrorEnum.INVALIDATE_PARAM_EXCEPTION.setMsg("用户ID不能为空"));
        }

        ClubMember clubMember = clubMemberService.apply(clubId, userId);
        return ResponseResultUtil.renderSuccess(clubMember);
    }

    @DeleteMapping("/{id}")
    @ApiOperation("取消申请")
    public ResponseResult cancel(@PathVariable Integer id) {
        clubMemberService.cancelApplication(id);
        return ResponseResultUtil.renderSuccess("取消申请成功");
    }

    @GetMapping("/club/{clubId}")
    @ApiOperation("查询社团的所有成员申请")
    public ResponseResult getByClub(@PathVariable Integer clubId) {
        return ResponseResultUtil.renderSuccess(clubMemberService.getByClubId(clubId));
    }

    @GetMapping("/user/{userId}")
    @ApiOperation("查询用户的所有社团申请")
    public ResponseResult getByUser(@PathVariable Integer userId) {
        return ResponseResultUtil.renderSuccess(clubMemberService.getByUserId(userId));
    }

    @GetMapping("/count/{clubId}")
    @ApiOperation("查询社团成员人数")
    public ResponseResult getCount(@PathVariable Integer clubId) {
        return ResponseResultUtil.renderSuccess(clubMemberService.getMemberCount(clubId));
    }

    @PutMapping("/{id}")
    @ApiOperation("更新申请状态")
    public ResponseResult updateStatus(@PathVariable Integer id, @RequestBody Integer status) {
        clubMemberService.updateStatus(id, status);
        return ResponseResultUtil.renderSuccess("状态更新成功");
    }
}