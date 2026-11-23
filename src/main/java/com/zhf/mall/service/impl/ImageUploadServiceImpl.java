package com.zhf.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zhf.mall.common.ResultCode;
import com.zhf.mall.dto.response.ImageUploadResponseDTO;
import com.zhf.mall.entity.UploadedImage;
import com.zhf.mall.entity.User;
import com.zhf.mall.exception.BusinessException;
import com.zhf.mall.mapper.UploadedImageMapper;
import com.zhf.mall.mapper.UserMapper;
import com.zhf.mall.service.ImageUploadService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.MemoryCacheImageInputStream;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Locale;
import java.util.UUID;

/**
 * 通用图片上传与读取业务实现类。
 * 通过 ImageIO 解码真实像素防范伪造扩展名/畸形图片攻击，并利用事务同步回调保证文件与数据库记录的一致性。
 */
@Service
public class ImageUploadServiceImpl implements ImageUploadService {
    private static final Logger log = LoggerFactory.getLogger(ImageUploadServiceImpl.class);
    /** 单张图片最大字节数：5MB。 */
    private static final long MAX_BYTES = 5L * 1024 * 1024;
    /** 单张图片最大总像素数：2400 万像素，防止高压缩比解压炸弹导致内存溢出。 */
    private static final long MAX_PIXELS = 24_000_000;
    private final UploadedImageMapper images;
    private final UserMapper users;
    private final Path directory;

    public ImageUploadServiceImpl(UploadedImageMapper images, UserMapper users,
                                  @Value("${app.upload-dir}") Path directory) {
        this.images = images;
        this.users = users;
        this.directory = directory.toAbsolutePath().normalize();
    }

    @Override
    @Transactional(rollbackFor = IOException.class)
    public ImageUploadResponseDTO upload(String username, String purpose, MultipartFile file) throws IOException {
        if (!"GOODS".equals(purpose) && !"AVATAR".equals(purpose))
            throw new BusinessException(ResultCode.BAD_REQUEST, "purpose 只支持 GOODS 或 AVATAR");
        if (file.isEmpty()) throw new BusinessException(ResultCode.BAD_REQUEST, "请选择图片文件");
        if (file.getSize() > MAX_BYTES) throw new BusinessException(ResultCode.FILE_TOO_LARGE);

        User owner = users.selectOne(new LambdaQueryWrapper<User>().select(User::getId).eq(User::getUsername, username));
        if (owner == null) throw new BusinessException(ResultCode.UNAUTHORIZED);
        byte[] bytes = file.getBytes();
        ImageInfo info = inspect(bytes);
        String id = UUID.randomUUID().toString();
        String url = "/api/media/images/" + id;

        Files.createDirectories(directory);
        Path path = Files.createFile(directory.resolve(id));
        // 数据库插入失败或写文件中断时，随事务回滚清理本次创建的文件。
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCompletion(int status) {
                if (status == STATUS_ROLLED_BACK) {
                    try {
                        Files.deleteIfExists(path);
                    } catch (IOException e) {
                        log.error("回滚上传时未能删除文件 {}", id, e);
                    }
                }
            }
        });
        Files.write(path, bytes);
        var image = new UploadedImage(id, owner.getId(), purpose, id, url, info.mimeType(),
                bytes.length, info.width(), info.height(), LocalDateTime.now(ZoneOffset.UTC));
        if (images.insertImage(image) != 1) throw new IllegalStateException("上传记录保存失败");
        return new ImageUploadResponseDTO(id, url, info.width(), info.height(), bytes.length);
    }

    private record ImageInfo(String mimeType, int width, int height) {}

    private ImageInfo inspect(byte[] bytes) {
        try (var input = new MemoryCacheImageInputStream(new ByteArrayInputStream(bytes))) {
            var readers = ImageIO.getImageReaders(input);
            if (!readers.hasNext()) throw new BusinessException(ResultCode.UNSUPPORTED_FILE_TYPE);
            ImageReader reader = readers.next();
            try {
                String mime = switch (reader.getFormatName().toLowerCase(Locale.ROOT)) {
                    case "jpeg", "jpg" -> "image/jpeg";
                    case "png" -> "image/png";
                    case "webp" -> "image/webp";
                    default -> throw new BusinessException(ResultCode.UNSUPPORTED_FILE_TYPE);
                };
                reader.setInput(input, true, true);
                int width = reader.getWidth(0);
                int height = reader.getHeight(0);
                if (width <= 0 || height <= 0 || width > 16384 || height > 16384 || (long) width * height > MAX_PIXELS)
                    throw new BusinessException(ResultCode.BAD_REQUEST, "图片边长不能超过 16384 像素，总像素不能超过 2400 万");
                reader.read(0); // 验证像素可以解码，不能只凭请求 MIME 或文件头接受图片。
                return new ImageInfo(mime, width, height);
            } finally {
                reader.dispose();
            }
        } catch (IOException | IllegalArgumentException | IndexOutOfBoundsException ex) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "图片内容损坏或无法读取");
        }
    }

    @Override
    public StoredImage read(UUID id) {
        String mime = images.findStoredMimeType(id.toString());
        if (mime == null) throw new BusinessException(ResultCode.NOT_FOUND);
        Path path = directory.resolve(id.toString());
        if (!Files.isRegularFile(path)) throw new BusinessException(ResultCode.NOT_FOUND);
        return new StoredImage(mime, new FileSystemResource(path));
    }
}
