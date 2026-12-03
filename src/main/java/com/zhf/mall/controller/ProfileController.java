package com.zhf.mall.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.zhf.mall.common.Result;
import com.zhf.mall.dto.query.MyGoodsQueryDTO;
import com.zhf.mall.dto.response.GoodsListItemDTO;
import com.zhf.mall.dto.response.PageResponseDTO;
import com.zhf.mall.service.ProfileService;
import com.zhf.mall.dto.response.UserOverviewResponseDTO;
import com.zhf.mall.dto.response.GoodsDetailDTO.SellerDetailDTO;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 用户资料与头像控制器，提供当前登录用户的资料读写、概览统计、头像上传读取及卖家公开资料查询。
 */
@RestController
@RequestMapping("/api")
public class ProfileController {
    @Resource private ProfileService profiles;

    /**
     * 获取当前登录用户的个人中心概览（公开地区、粉丝数、关注数与信用标签）。
     *
     * @param auth 当前登录用户认证信息
     * @return 个人中心概览数据
     */
    @GetMapping("/users/me/overview")
    public Result<UserOverviewResponseDTO> overview(Authentication auth) {
        return Result.success(profiles.overview(auth.getName()));
    }

    /**
     * 获取当前登录用户的基础资料（ID、用户名、昵称、头像地址）。
     *
     * @param auth 当前登录用户认证信息
     * @return 当前用户基础资料
     */
    @GetMapping("/users/me")
    public Result<ProfileService.Profile> me(Authentication auth) {
        return Result.success(profiles.get(auth.getName()));
    }

    /**
     * 局部更新当前登录用户资料，支持单独更新昵称、更换头像或传 {@code null} 清除头像。
     *
     * @param auth 当前登录用户认证信息
     * @param body JSON 对象，仅允许包含 {@code nickname} 和 {@code avatarFileId}
     * @return 更新后的用户资料
     */
    @PatchMapping("/users/me")
    public Result<ProfileService.Profile> update(Authentication auth, @RequestBody JsonNode body) {
        return Result.success(profiles.update(auth.getName(), body));
    }

    /**
     * 上传当前用户的新头像文件（仅支持 512KB 以内的 PNG 或 JPEG）。
     * 上传成功后需再调用 {@code PATCH /api/users/me} 绑定返回的 {@code avatarFileId}。
     *
     * @param auth 当前登录用户认证信息
     * @param file 上传的头像二进制文件
     * @return 头像文件 ID 与访问 URL
     */
    @PostMapping(value = "/users/me/avatar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Result<ProfileService.Upload> upload(Authentication auth, @RequestParam("file") MultipartFile file) throws java.io.IOException {
        return Result.success(profiles.upload(auth.getName(), file));
    }

    /**
     * 读取头像二进制内容，附加 {@code X-Content-Type-Options: nosniff} 防止浏览器嗅探为可执行脚本。
     *
     * @param id 头像文件 ID
     * @return 带有对应图片 MIME 类型的字节流响应
     */
    @GetMapping("/media/avatars/{id}")
    public ResponseEntity<byte[]> avatar(@PathVariable String id) {
        ProfileService.Avatar avatar = profiles.avatar(id);
        return ResponseEntity.ok().contentType(MediaType.parseMediaType(avatar.contentType()))
                .header("X-Content-Type-Options", "nosniff").body(avatar.bytes());
    }

    /**
     * 获取指定用户的公开卖家资料摘要，不暴露登录用户名等私密字段。
     *
     * @param id 用户主键 ID
     * @return 卖家公开资料摘要
     */
    @GetMapping("/users/{id}")
    public Result<SellerDetailDTO> get(@PathVariable String id) {
        return Result.success(profiles.getSeller(id));
    }


    /**
     * 获取当前登录用户发布的商品列表。
     *
     * @param query 分页查询参数
     * @param auth 当前登录用户认证信息
     * @return 商品列表
     */
    @GetMapping("/users/me/goods")
    public Result<PageResponseDTO<GoodsListItemDTO>> getMyGoods(@Valid @ModelAttribute MyGoodsQueryDTO query, Authentication auth) {
        PageResponseDTO<GoodsListItemDTO> page = profiles.getMyGoods(auth.getName(), query);
        return Result.success(page);
    }
}
