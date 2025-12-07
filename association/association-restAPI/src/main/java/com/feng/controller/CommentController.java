package com.feng.controller;

import com.feng.entity.Comment;
import com.feng.entity.ResponseResult;
import com.feng.entity.User;
import com.feng.enums.ErrorEnum;
import com.feng.exception.BusinessException;
import com.feng.service.CommentService;
import com.feng.service.UserSessionService;
import com.feng.service.UserService;
import com.feng.util.ResponseResultUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@RequestMapping("/comments")
@CrossOrigin
@Api(tags = "评论管理")
public class CommentController {

    @Autowired
    private CommentService commentService;

    @Autowired
    private UserSessionService userSessionService;

    @Autowired
    private UserService userService;

    @GetMapping("/{targetType}/{targetId}")
    @ApiOperation("获取目标的评论列表")
    public ResponseResult getComments(@PathVariable String targetType,
                                      @PathVariable Integer targetId) {
        List<Comment> comments = commentService.getCommentsByTarget(targetType, targetId);
        return ResponseResultUtil.renderSuccess(comments);
    }

    @PostMapping
    @ApiOperation("添加评论")
    public ResponseResult addComment(@RequestBody Comment comment,
                                     HttpServletRequest request) {
        String token = request.getParameter("token");
        if (!StringUtils.hasText(token)) {
            throw new BusinessException(ErrorEnum.USER_NOT_LOGIN);
        }

        // 修正：使用 getUserId() 而不是 getUserByToken()
        Integer userId = userSessionService.getUserId(token);
        if (userId == null || userId <= 0) {
            throw new BusinessException(ErrorEnum.USER_NOT_LOGIN);
        }

        // 通过 UserService 获取用户信息
        User currentUser = userService.getById(userId);
        if (currentUser == null) {
            throw new BusinessException(ErrorEnum.USER_NOT_LOGIN);
        }

        comment.setUserId(currentUser.getId());
        Comment savedComment = commentService.addComment(comment);
        return ResponseResultUtil.renderSuccess(savedComment);
    }

    @DeleteMapping("/{id}")
    @ApiOperation("删除评论")
    public ResponseResult deleteComment(@PathVariable Integer id,
                                        HttpServletRequest request) {
        String token = request.getParameter("token");
        if (!StringUtils.hasText(token)) {
            throw new BusinessException(ErrorEnum.USER_NOT_LOGIN);
        }

        Integer userId = userSessionService.getUserId(token);
        User currentUser = userService.getById(userId);

        if (currentUser == null) {
            throw new BusinessException(ErrorEnum.USER_NOT_LOGIN);
        }

        Comment comment = commentService.getById(id);

        // 修正：使用正确的错误枚举
        if (!comment.getUserId().equals(currentUser.getId())) {
            throw new BusinessException(ErrorEnum.BUSINESS_EXCEPTION.setMsg("没有权限删除此评论"));
        }

        commentService.deleteComment(id);
        return ResponseResultUtil.renderSuccess("删除成功");
    }
}