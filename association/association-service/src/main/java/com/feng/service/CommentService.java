package com.feng.service;

import com.feng.entity.Comment;
import java.util.List;

public interface CommentService {
    List<Comment> getCommentsByTarget(String targetType, Integer targetId);
    List<Comment> getCommentsByUser(Integer userId);
    Comment addComment(Comment comment);
    boolean deleteComment(Integer id);
    Comment getById(Integer id);  // 新增方法
}