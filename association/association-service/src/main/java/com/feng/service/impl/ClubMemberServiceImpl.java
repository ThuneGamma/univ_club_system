package com.feng.service.impl;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.mapper.Wrapper;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.feng.dao.ClubMemberMapper;
import com.feng.entity.ClubMember;
import com.feng.entity.User;
import com.feng.enums.ErrorEnum;
import com.feng.exception.BusinessException;
import com.feng.service.ClubMemberService;
import com.feng.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ClubMemberServiceImpl extends ServiceImpl<ClubMemberMapper, ClubMember> implements ClubMemberService {

    @Autowired
    private ClubMemberMapper clubMemberMapper;

    @Autowired
    private UserService userService;

    @Override
    public ClubMember apply(Integer clubId, Integer userId) {
        // 检查用户是否存在
        User user = userService.getById(userId);
        if (user == null) {
            throw new BusinessException(ErrorEnum.BUSINESS_EXCEPTION.setMsg("用户不存在"));
        }

        // 检查是否已经申请过
        Wrapper<ClubMember> queryWrapper = new EntityWrapper<>();
        ((EntityWrapper<ClubMember>) queryWrapper).eq("club_id", clubId).eq("user_id", userId);
        List<ClubMember> existingList = clubMemberMapper.selectList(queryWrapper);
        if (existingList != null && !existingList.isEmpty()) {
            throw new BusinessException(ErrorEnum.BUSINESS_EXCEPTION.setMsg("您已经申请过该社团"));
        }

        // 创建申请记录
        ClubMember clubMember = new ClubMember();
        clubMember.setClubId(clubId);
        clubMember.setUserId(userId);
        clubMember.setStatus(0); // 待审核

        clubMemberMapper.insert(clubMember);
        return clubMember;
    }

    @Override
    public void cancelApplication(Integer id) {
        clubMemberMapper.deleteById(id);
    }

    @Override
    public List<ClubMember> getByClubId(Integer clubId) {
        return clubMemberMapper.findByClubId(clubId);
    }

    @Override
    public List<ClubMember> getByUserId(Integer userId) {
        return clubMemberMapper.findByUserId(userId);
    }

    @Override
    public Integer getMemberCount(Integer clubId) {
        return clubMemberMapper.countByClubId(clubId);
    }

    @Override
    public void updateStatus(Integer id, Integer status) {
        ClubMember clubMember = selectById(id);
        if (clubMember != null) {
            clubMember.setStatus(status);
            updateById(clubMember);
        }
    }

    @Override
    public ClubMember selectById(Integer id) {
        return super.selectById(id);
    }
}