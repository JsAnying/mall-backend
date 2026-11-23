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

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ImageUploadController {
    private final ImageUploadService images;

    /**
     * 上传图片
     */
    @PostMapping(value = "/uploads/images", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Result<ImageUploadResponseDTO> upload(Authentication auth, @RequestParam String purpose,
                                                  @RequestParam MultipartFile file) throws IOException {
        return Result.success(images.upload(auth.getName(), purpose, file));
    }

    /**
     * 读取图片
     */
    @GetMapping("/media/images/{fileId}")
    public ResponseEntity<Resource> read(@PathVariable UUID fileId) {
        var image = images.read(fileId);
        return ResponseEntity.ok().contentType(MediaType.parseMediaType(image.mimeType()))
                .header("X-Content-Type-Options", "nosniff").body(image.resource());
    }
}
