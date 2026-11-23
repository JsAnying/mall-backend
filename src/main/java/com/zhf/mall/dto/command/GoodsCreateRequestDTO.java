package com.zhf.mall.dto.command;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.List;

public record GoodsCreateRequestDTO(
        @NotBlank @Size(max = 32) String categoryId,
        @NotBlank @Size(max = 32) String typeId,
        @NotBlank @Size(min = 2, max = 80) String title,
        @NotBlank @Size(min = 10, max = 2000) String description,
        @NotNull @Positive @Digits(integer = 6, fraction = 2) BigDecimal price,
        @NotBlank @Pattern(regexp = "NEW|NEAR_NEW|LIKE_NEW|GOOD|USED") String condition,
        @NotNull @Size(min = 1, max = 9) List<@NotBlank @Size(max = 64) String> imageIds,
        @NotBlank @Size(max = 50) String location
) {
    public GoodsCreateRequestDTO {
        title = title == null ? null : title.strip();
        description = description == null ? null : description.strip();
        location = location == null ? null : location.strip();
    }
}
