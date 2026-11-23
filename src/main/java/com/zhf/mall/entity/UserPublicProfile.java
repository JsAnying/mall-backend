package com.zhf.mall.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

/** 用户允许公开的扩展资料，对应 user_public_profiles 表。 */
@Data
@TableName("user_public_profiles")
public class UserPublicProfile {
    /** 关联的用户主键，对应 user.id（与主账号表共享主键）。 */
    @TableId(value = "user_id", type = IdType.INPUT)
    private Long userId;
    /** 公开常驻地区展示文案（如“广东省”）。 */
    private String regionLabel;
    /** 最近活跃时间（UTC）。 */
    private LocalDateTime lastActiveAt;
    /** 最近更新时间（UTC）。 */
    private LocalDateTime updatedAt;
}
