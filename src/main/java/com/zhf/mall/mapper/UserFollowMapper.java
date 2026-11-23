package com.zhf.mall.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/** 联合主键表使用明确的查询，避免单主键 CRUD 的错误语义。 */
@Mapper
public interface UserFollowMapper {
    @Select("SELECT COUNT(*) FROM user_follows WHERE followed_id = #{userId}")
    Long countFollowers(@Param("userId") Long userId);

    @Select("SELECT COUNT(*) FROM user_follows WHERE follower_id = #{userId}")
    Long countFollowing(@Param("userId") Long userId);
}
