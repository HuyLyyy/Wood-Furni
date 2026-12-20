package com.woodfurni.catalog.category.dto;

import com.woodfurni.catalog.category.model.CategoryEnvironment;
import com.woodfurni.catalog.category.model.CategoryStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CategoryRequest {

    @NotBlank(message = "Tên là bắt buộc")
    private String name;

    private String slug;

    @NotNull(message = "Môi trường là bắt buộc")
    private CategoryEnvironment environment;

    private String parentId;

    @Builder.Default
    private Integer order = 0;

    @Builder.Default
    private CategoryStatus status = CategoryStatus.ACTIVE;
}
