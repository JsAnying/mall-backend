package com.zhf.mall.dto.command;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.List;

/**
 * 编辑已发布闲置商品请求参数。
 * 在发布参数基础上额外要求传入最后读取的商品版本号 {@code version}，用于乐观锁并发控制。
 *
 * @param categoryId  一级分类 ID
 * @param typeId      所属分类下的商品类型 ID
 * @param title       商品标题（2～80 字符）
 * @param description 商品描述（10～2000 字符）
 * @param price       售价（大于 0，整数最多 6 位，小数最多 2 位）
 * @param condition   成色编码（NEW、NEAR_NEW、LIKE_NEW、GOOD、USED）
 * @param imageIds    已上传商品图片的文件 ID 列表（1～9 张，第一张作为封面）
 * @param location    商品所在城市或地区（1～50 字符）
 * @param version     当前商品数据版本号（至少为 1）
 */
public record GoodsUpdateRequestDTO(
        @NotBlank @Size(max = 32) String categoryId,
        @NotBlank @Size(max = 32) String typeId,
        @NotBlank @Size(min = 2, max = 80) String title,
        @NotBlank @Size(min = 10, max = 2000) String description,
        @NotNull @Positive @Digits(integer = 6, fraction = 2) BigDecimal price,
        @NotBlank @Pattern(regexp = "NEW|NEAR_NEW|LIKE_NEW|GOOD|USED") String condition,
        @NotNull @Size(min = 1, max = 9) List<@NotBlank @Size(max = 64) String> imageIds,
        @NotBlank @Size(max = 50) String location,
        @NotNull @Min(1) Integer version
) {
    public GoodsUpdateRequestDTO {
        title = title == null ? null : title.strip();
        description = description == null ? null : description.strip();
        location = location == null ? null : location.strip();
    }
}
