package com.zhf.mall.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

/** 关注关系，联合主键为 (follower_id, followed_id)，没有单字段主键。 */
@Data
@TableName("user_follows")
public class UserFollow {
    /** 发起关注的用户主键，对应 user.id。 */
    private Long followerId;
    /** 被关注的用户主键，对应 user.id。 */
    private Long followedId;
    /** 建立关注关系的时间（UTC）。 */
    private LocalDateTime createdAt;
}
