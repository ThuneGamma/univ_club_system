package com.feng.controller;

import com.feng.entity.ClubMember;
import com.feng.entity.ResponseResult;
import com.feng.service.ClubMemberService;
import com.feng.util.ResponseResultUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>
 * 社团成员管理前端控制器
 * </p>
 *
 * @author rf
 * @since 2019-03-03
 */
@RestController
@RequestMapping("/clubMembers")
@Api(tags = "社团成员管理接口", value = "社团成员管理接口")
public class ClubMemberController {

    @Autowired
    private ClubMemberService clubMemberService;

    @ApiOperation(value = "查询社团的所有成员申请", notes = "查询社团的所有成员申请")
    @GetMapping("/club/{clubId}")
    public ResponseResult getByClub(@PathVariable("clubId") Integer clubId) {
        List<ClubMember> members = clubMemberService.getByClubId(clubId);
        return ResponseResultUtil.renderSuccess(members);
    }

    @ApiOperation(value = "通过id获取一个成员申请", notes = "通过id获取一个成员申请")
    @GetMapping("/{id}")
    public ResponseResult getById(@PathVariable("id") Integer id) {
        ClubMember member = clubMemberService.selectById(id);
        return ResponseResultUtil.renderSuccess(member);
    }

    @PutMapping("/{id}")
    @ApiOperation("更新申请状态")
    public ResponseResult updateStatus(@PathVariable Integer id, @RequestBody Integer status) {
        clubMemberService.updateStatus(id, status);
        return ResponseResultUtil.renderSuccess("状态更新成功");
    }

    @ApiOperation(value = "删除成员记录", notes = "删除成员记录")
    @DeleteMapping("/{id}")
    public ResponseResult delete(@PathVariable("id") Integer id) {
        clubMemberService.cancelApplication(id);
        return ResponseResultUtil.renderSuccess("删除成功");
    }
}