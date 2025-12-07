package com.feng.service.impl;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.mapper.Wrapper;
import com.feng.dao.CommentMapper;
import com.feng.entity.Comment;
import com.feng.entity.User;
import com.feng.service.CommentService;
import com.feng.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CommentServiceImpl implements CommentService {

    @Autowired
    private CommentMapper commentMapper;

    @Autowired
    private UserService userService;

    @Override
    public List<Comment> getCommentsByTarget(String targetType, Integer targetId) {
        List<Comment> comments = commentMapper.getCommentsByTarget(targetType, targetId);

        for (Comment comment : comments) {
            comment.setUser(userService.getById(comment.getUserId()));
            comment.setReplies(getRepliesByParentId(comment.getId()));
        }

        return comments;
    }

    private List<Comment> getRepliesByParentId(Integer parentId) {
        Wrapper<Comment> wrapper = new EntityWrapper<>();
        wrapper.eq("parent_id", parentId)
                .eq("status", 1)
                .orderBy("create_time", true);

        List<Comment> replies = commentMapper.selectList(wrapper);
        for (Comment reply : replies) {
            reply.setUser(userService.getById(reply.getUserId()));
        }

        return replies;
    }

    @Override
    @Transactional
    public Comment addComment(Comment comment) {
        comment.setStatus(1); // 直接通过审核
        commentMapper.insert(comment);
        return comment;
    }

    @Override
    public boolean deleteComment(Integer id) {
        return commentMapper.deleteById(id) > 0;
    }

    @Override
    public List<Comment> getCommentsByUser(Integer userId) {
        List<Comment> comments = commentMapper.getCommentsByUser(userId);

        for (Comment comment : comments) {
            comment.setUser(userService.getById(comment.getUserId()));
        }

        return comments;
    }
    public Comment getById(Integer id) {
        return commentMapper.selectById(id);
    }
}