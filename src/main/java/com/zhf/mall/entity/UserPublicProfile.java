package com.zhf.mall.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

/** 用户允许公开的资料，对应 user_public_profiles。 */
@Data
@TableName("user_public_profiles")
public class UserPublicProfile {
    @TableId(value = "user_id", type = IdType.INPUT)
    private Long userId;
    private String regionLabel;
    private LocalDateTime lastActiveAt;
    private LocalDateTime updatedAt;
}
