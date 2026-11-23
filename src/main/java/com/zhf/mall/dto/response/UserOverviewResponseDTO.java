package com.zhf.mall.dto.response;

/** 个人中心概览；未提供的公开地区和信用标签为 null。 */
public record UserOverviewResponseDTO(
        String regionLabel,
        Long followerCount,
        Long followingCount,
        String creditLabel
) {}
