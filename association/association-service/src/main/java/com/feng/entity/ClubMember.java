package com.feng.entity;

import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import com.baomidou.mybatisplus.enums.IdType;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;

@TableName("user_club")  // 指定实际的表名
@ApiModel("社团成员实体")
public class ClubMember implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    @ApiModelProperty("成员ID")
    private Integer id;

    @ApiModelProperty("用户ID")
    private Integer userId;

    @ApiModelProperty("社团ID")
    private Integer clubId;

    @ApiModelProperty("审核状态：0-待审核，1-已通过，2-已拒绝")
    private Integer status;

    @ApiModelProperty("用户姓名")
    @TableField(exist = false)  // 告诉MyBatis这不是数据库字段
    private String userName;

    // Getters and Setters
    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }


    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }

    public Integer getClubId() { return clubId; }
    public void setClubId(Integer clubId) { this.clubId = clubId; }

    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
}