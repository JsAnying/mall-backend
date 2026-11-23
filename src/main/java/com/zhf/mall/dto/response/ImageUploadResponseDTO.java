package com.zhf.mall.dto.response;

/**
 * 图片上传成功后的响应元数据。
 *
 * @param fileId 图片文件唯一标识（UUID）
 * @param url    图片读取接口的相对路径（如 {@code /api/media/images/{fileId}}）
 * @param width  图片像素宽度
 * @param height 图片像素高度
 * @param size   图片字节大小
 */
public record ImageUploadResponseDTO(String fileId, String url, int width, int height, long size) {}
