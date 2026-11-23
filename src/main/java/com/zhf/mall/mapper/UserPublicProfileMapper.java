package com.zhf.mall.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zhf.mall.entity.UserPublicProfile;
import org.apache.ibatis.annotations.Mapper;

/** 用户公开扩展资料（{@code user_public_profiles} 表）数据库操作。 */
@Mapper
public interface UserPublicProfileMapper extends BaseMapper<UserPublicProfile> {}
