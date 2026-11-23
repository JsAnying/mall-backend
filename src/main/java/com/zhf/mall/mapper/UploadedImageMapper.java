package com.zhf.mall.mapper;

import com.zhf.mall.entity.UploadedImage;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface UploadedImageMapper {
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
