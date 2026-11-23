package com.zhf.mall.controller;

import com.zhf.mall.common.Result;
import com.zhf.mall.dto.response.ImageUploadResponseDTO;
import com.zhf.mall.service.ImageUploadService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.util.UUID;

/**
 * 通用图片上传与读取控制器，负责商品图片等媒体文件的持久化存储与按 ID 读取。
 */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ImageUploadController {
    private final ImageUploadService images;

    /**
     * 上传图片文件（支持 PNG、JPEG、WebP，经过真实像素解码校验）。
     *
     * @param auth    当前登录用户认证信息
     * @param purpose 图片用途标识（如 {@code GOODS} 或 {@code AVATAR}）
     * @param file    上传的图片文件
     * @return 图片文件 ID、访问 URL、宽高像素与字节大小
     */
    @PostMapping(value = "/uploads/images", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Result<ImageUploadResponseDTO> upload(Authentication auth, @RequestParam String purpose,
                                                  @RequestParam MultipartFile file) throws IOException {
        return Result.success(images.upload(auth.getName(), purpose, file));
    }

    /**
     * 按文件 UUID 读取已上传的图片资源，附加 {@code nosniff} 响应头防止 MIME 嗅探。
     *
     * @param fileId 图片文件 UUID
     * @return 图片二进制流响应
     */
    @GetMapping("/media/images/{fileId}")
    public ResponseEntity<Resource> read(@PathVariable UUID fileId) {
        var image = images.read(fileId);
        return ResponseEntity.ok().contentType(MediaType.parseMediaType(image.mimeType()))
                .header("X-Content-Type-Options", "nosniff").body(image.resource());
    }
}
