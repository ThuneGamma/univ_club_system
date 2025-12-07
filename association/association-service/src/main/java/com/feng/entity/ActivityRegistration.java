package com.feng.entity;

import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.enums.IdType;
import lombok.Data;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;

@Data
public class ActivityRegistration implements Serializable {
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    @NotNull(message = "活动ID不能为空")
    private Integer activityId;

    @NotNull(message = "用户ID不能为空")
    private Integer userId;

    private Date registrationTime;
    private Integer status; // 0-待审核,1-已通过,2-已拒绝

    // 新增用户信息字段
    private String userName;
    private Integer userGender;
    private String userInstitute;
}