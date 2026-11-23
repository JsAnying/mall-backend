package com.zhf.mall.service;

import com.zhf.mall.dto.response.ImageUploadResponseDTO;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.util.UUID;

public interface ImageUploadService {
    ImageUploadResponseDTO upload(String username, String purpose, MultipartFile file) throws IOException;
    StoredImage read(UUID id);

    record StoredImage(String mimeType, Resource resource) {}
}
