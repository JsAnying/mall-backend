package com.zhf.mall.mapper;

import com.zhf.mall.entity.UploadedImage;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.List;

@Mapper
public interface UploadedImageMapper {
    @Select("""
            <script>
            SELECT COUNT(*) FROM uploaded_files
            WHERE owner_id = #{ownerId} AND purpose = 'GOODS' AND id IN
            <foreach collection="ids" item="id" open="(" separator="," close=")">#{id}</foreach>
            </script>
            """)
    int countGoodsImages(@Param("ownerId") Long ownerId, @Param("ids") List<String> ids);

    @Insert("""
            INSERT INTO uploaded_files
                (id, owner_id, purpose, storage_path, url, mime_type, size_bytes, width, height, created_at)
            VALUES (#{id}, #{ownerId}, #{purpose}, #{storagePath}, #{url}, #{mimeType},
                    #{sizeBytes}, #{width}, #{height}, #{createdAt})
            """)
    int insertImage(UploadedImage image);

    @Select("SELECT mime_type FROM uploaded_files WHERE id = #{id} AND storage_path = id")
    String findStoredMimeType(String id);
}
