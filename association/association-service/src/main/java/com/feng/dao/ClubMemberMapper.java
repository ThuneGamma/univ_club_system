package com.feng.dao;

import com.baomidou.mybatisplus.mapper.BaseMapper;
import com.feng.entity.ClubMember;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ClubMemberMapper extends BaseMapper<ClubMember> {

    List<ClubMember> findByClubId(@Param("clubId") Integer clubId);

    List<ClubMember> findByUserId(@Param("userId") Integer userId);

    Integer countByClubId(@Param("clubId") Integer clubId);

    List<ClubMember> selectByClubId(Integer clubId);
}