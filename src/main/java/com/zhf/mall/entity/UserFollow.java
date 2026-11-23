package com.zhf.mall.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

/** 关注关系，联合主键为 (follower_id, followed_id)，没有单字段主键。 */
@Data
@TableName("user_follows")
public class UserFollow {
    /** 发起关注的人。 */
    private Long followerId;
    /** 被关注的人。 */
    private Long followedId;
    private LocalDateTime createdAt;
}
