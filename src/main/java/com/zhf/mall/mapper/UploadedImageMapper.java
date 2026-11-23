package com.zhf.mall.mapper;

import com.zhf.mall.entity.UploadedImage;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.List;

/**
 * 已上传图片元数据（{@code uploaded_files} 表）数据库操作。
 */
@Mapper
public interface UploadedImageMapper {
    /**
     * 统计指定用户本人已上传且用途为 {@code GOODS} 的匹配图片数量，用于发布商品时校验图片归属。
     */
    @Select("""
            <script>
            SELECT COUNT(*) FROM uploaded_files
            WHERE owner_id = #{ownerId} AND purpose = 'GOODS' AND id IN
            <foreach collection="ids" item="id" open="(" separator="," close=")">#{id}</foreach>
            </script>
            """)
    int countGoodsImages(@Param("ownerId") Long ownerId, @Param("ids") List<String> ids);

    /** 写入单条上传图片元数据记录。 */
    @Insert("""
            INSERT INTO uploaded_files
                (id, owner_id, purpose, storage_path, url, mime_type, size_bytes, width, height, created_at)
            VALUES (#{id}, #{ownerId}, #{purpose}, #{storagePath}, #{url}, #{mimeType},
                    #{sizeBytes}, #{width}, #{height}, #{createdAt})
            """)
    int insertImage(UploadedImage image);

    /**
     * 查询已落盘图片的真实 MIME 类型；同时要求 {@code storage_path = id}，防止路径穿越。
     */
    @Select("SELECT mime_type FROM uploaded_files WHERE id = #{id} AND storage_path = id")
    String findStoredMimeType(String id);
}
