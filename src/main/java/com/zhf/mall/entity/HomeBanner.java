package com.zhf.mall.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.NoArgsConstructor;

/** 首页宣传内容，对应 home_banners 表。 */
@Data
@NoArgsConstructor
@TableName("home_banners")
public class HomeBanner {
    /** 数据库自增主键。 */
    @TableId(type = IdType.AUTO)
    private Long id;
    /** 主标题文案。 */
    private String title;
    /** 副标题或补充说明。 */
    private String subtitle;
    /** 行动按钮文案。 */
    private String buttonText;
    /** 主视觉背景或配图访问路径。 */
    private String imageUrl;
    /** 点击跳转的目标一级分类 ID；可为空。 */
    private String targetCategoryId;
    /** 展示排序，数值越小越靠前。 */
    private Integer sortOrder;
    /** 是否启用：1 为启用，0 为停用。 */
    private Integer enabled;
}
