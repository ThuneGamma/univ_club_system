package com.feng.dao;

import com.baomidou.mybatisplus.mapper.BaseMapper;
import com.feng.entity.Comment;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface CommentMapper extends BaseMapper<Comment> {
    List<Comment> getCommentsByTarget(@Param("targetType") String targetType,
                                      @Param("targetId") Integer targetId);

    List<Comment> getCommentsByUser(@Param("userId") Integer userId);
}