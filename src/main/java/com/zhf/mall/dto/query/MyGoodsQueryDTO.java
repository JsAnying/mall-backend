package com.zhf.mall.dto.query;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

/** 当前登录用户已发布商品的筛选和分页参数。 */
@Data
public class MyGoodsQueryDTO {

    @NotNull(message = "查询范围不能为空")
    @Pattern(regexp = "all|showcase", message = "查询范围只支持 all 或 showcase")
    private String scope = "all";

    @Pattern(regexp = "ON_SALE|RESERVED|SOLD|OFF_SHELF", message = "不支持的商品状态" )
    private String status;

    @NotNull(message = "页码不能为空")
    @Min(value = 1, message = "页码不能小于1")
    private Integer page = 1;

    @NotNull(message = "页大小不能为空")
    @Min(value = 1, message = "页大小不能小于1")
    @Max(value = 50, message = "页大小不能大于50")
    private Integer size = 20;
}
