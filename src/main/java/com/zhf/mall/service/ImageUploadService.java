package com.zhf.mall.service;

import com.zhf.mall.dto.response.ImageUploadResponseDTO;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.util.UUID;

/**
 * 通用图片上传与读取业务接口。
 */
public interface ImageUploadService {

    /**
     * 校验图片格式、像素尺寸与解码完整性后落盘保存并记录数据库元数据。
     *
     * @param username 上传者用户名
     * @param purpose  用途标识（{@code GOODS} 或 {@code AVATAR}）
     * @param file     上传的图片文件
     * @return 上传成功的图片元数据
     * @throws IOException 文件读写失败时抛出
     */
    ImageUploadResponseDTO upload(String username, String purpose, MultipartFile file) throws IOException;

    /**
     * 按文件 UUID 读取已保存的图片及其真实 MIME 类型。
     *
     * @param id 图片文件 UUID
     * @return 包含 MIME 类型与文件资源的封装对象
     */
    StoredImage read(UUID id);

    /** 已存储图片的内容类型与文件系统资源。 */
    record StoredImage(String mimeType, Resource resource) {}
}
