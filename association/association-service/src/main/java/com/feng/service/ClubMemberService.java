package com.feng.service;

import com.feng.entity.ClubMember;

import java.util.List;

public interface ClubMemberService {

    ClubMember apply(Integer clubId, Integer userId);

    void cancelApplication(Integer id);

    List<ClubMember> getByClubId(Integer clubId);

    List<ClubMember> getByUserId(Integer userId);

    Integer getMemberCount(Integer clubId);

    void updateStatus(Integer id, Integer status);
    // 添加这个方法声明
    ClubMember selectById(Integer id);
}