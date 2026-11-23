package com.zhf.mall.entity;

import java.time.LocalDateTime;

/** uploaded_files 的上传元数据；storagePath 是相对于上传目录的服务端文件名。 */
public record UploadedImage(String id, Long ownerId, String purpose, String storagePath, String url,
                            String mimeType, long sizeBytes, int width, int height, LocalDateTime createdAt) {}
